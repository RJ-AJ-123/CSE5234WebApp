"""Temporary VPC Lambda entry point for the explicitly approved catalog replacement."""
import json
import os
import ssl
from decimal import Decimal
from pathlib import Path
from urllib.parse import urlparse

import pymysql

LEGACY_IDS = ('p1', 'p2', 'p3', 'p4', 'p5')


def handler(event, context):
    products = json.loads(Path('tessera-products.json').read_text(encoding='utf-8-sig'))['products']
    assert len(products) == 20 and len({p['id'] for p in products}) == 20
    assert all(p['id'].startswith('tessera-') and 1 <= p['availableQuantity'] <= 18 for p in products)
    url = urlparse(os.environ['DB_URL'].removeprefix('jdbc:'))
    assert url.path.strip('/') == 'cse5234'
    connection = pymysql.connect(
        host=url.hostname, port=url.port or 3306, database='cse5234',
        user=os.environ['DB_USERNAME'], password=os.environ['DB_PASSWORD'],
        ssl=ssl.create_default_context(cafile='global-bundle.pem'),
        connect_timeout=10, read_timeout=20, write_timeout=20,
        charset='utf8mb4', cursorclass=pymysql.cursors.DictCursor,
    )
    try:
        with connection.cursor() as cursor:
            cursor.execute('SELECT COUNT(*) AS count FROM CUSTOMER_ORDER')
            orders_before = cursor.fetchone()['count']
            cursor.execute('SELECT * FROM ITEM ORDER BY ID')
            before = cursor.fetchall()
            cursor.execute("SELECT TABLE_NAME, COLUMN_NAME FROM information_schema.KEY_COLUMN_USAGE "
                           "WHERE REFERENCED_TABLE_SCHEMA = 'cse5234' AND REFERENCED_TABLE_NAME = 'ITEM'")
            references = cursor.fetchall()
            if not event.get('apply', False):
                return json.loads(json.dumps({'before': before, 'orders': orders_before,
                                              'references': references}, default=str))
            if references:
                raise RuntimeError('ITEM has foreign-key dependents; replacement requires review.')
            # Existing new-catalog stock is never reset on a retry.
            sql = ('INSERT INTO ITEM (PRODUCT_ID, NAME, DESCRIPTION, AVAILABLE_QUANTITY, '
                   'UNIT_PRICE, IMAGE_URL, CATEGORY_ID, CATEGORY) VALUES (%s,%s,%s,%s,%s,%s,%s,%s) '
                   'ON DUPLICATE KEY UPDATE PRODUCT_ID = PRODUCT_ID')
            cursor.executemany(sql, [(p['id'], p['name'], p['description'], p['availableQuantity'],
                                     Decimal(str(p['price'])), p['imageUrl'], p['categoryId'], p['category'])
                                    for p in products])
            cursor.execute('DELETE FROM ITEM WHERE PRODUCT_ID IN (%s,%s,%s,%s,%s)', LEGACY_IDS)
            removed = cursor.rowcount
            cursor.execute("SELECT PRODUCT_ID, CATEGORY, AVAILABLE_QUANTITY, IMAGE_URL FROM ITEM "
                           "WHERE PRODUCT_ID LIKE 'tessera-%%' ORDER BY PRODUCT_ID")
            imported = cursor.fetchall()
            assert {p['PRODUCT_ID'] for p in imported} == {p['id'] for p in products}
            cursor.execute('SELECT COUNT(*) AS count FROM CUSTOMER_ORDER')
            orders_after = cursor.fetchone()['count']
            assert orders_before == orders_after
        connection.commit()
        return {'imported': imported, 'removedLegacyCount': removed, 'orderCount': orders_after}
    except Exception:
        connection.rollback()
        raise
    finally:
        connection.close()

# Tessera catalog

`tessera-products.json` holds the 20 product records and the final image prompts. Images were made with the built-in image generation tool, using individual prompts and varied natural settings, then encoded as WebP for the website. Final assets are in `frontend/public/images/tessera/`.

This is generated demonstration inventory, not evidence of physical stock or product authentication. Prices and quantities are illustrative. Stock was randomized once (1–18 per listing), persisted to MySQL, and is not randomized in the browser.

The inventory API reads the usual `cse5234.ITEM` table. Categories are derived from those records by the frontend; there is no mock catalog or frontend-only stock override.

## Replace the original sample catalog

`../seed.sql` adds these records idempotently. It does not delete products. The separately invoked import tool removes only the five explicitly retired `p1`–`p5` products, inserts the new catalog in one transaction, and preserves existing new-catalog stock on reruns. Order-line names and product IDs are historical snapshots, not foreign keys to ITEM. The tool checks for foreign keys before applying a replacement.

For a private RDS instance, `../tools/import_tessera_catalog.py` creates a temporary Lambda using inventory-management's existing VPC, security groups, execution role and database credentials. It verifies RDS TLS, writes no credentials to the repository, and deletes the temporary function afterward. It does not change the deployed inventory service.

Install PyMySQL into a temporary directory, then run a preview first:

```powershell
python -m pip install --target "$env:TEMP/tessera-catalog-packages" pymysql
python services/database/tools/import_tessera_catalog.py --packages-dir "$env:TEMP/tessera-catalog-packages" --report "$env:TEMP/tessera-catalog-before.json"
```

Review that report. After the image assets have been deployed, run the same command with `--apply` and a different report filename. This requires AWS CLI access to the team account (set the `AWS_ACCOUNT_ID` environment variable to its 12-digit ID) and permission to create/delete the temporary function and pass the inventory role. It does not create a new database, VPC, or API endpoint.

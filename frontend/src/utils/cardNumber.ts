export function cardNumberDigits(value: string): string {
  return value.replace(/\D/g, '').slice(0, 19);
}

export function formatCardNumber(value: string): string {
  return cardNumberDigits(value).replace(/(\d{4})(?=\d)/g, '$1 ');
}

const base64UrlToBase64 = (value: string): string => {
  const base64 = value.replace(/-/g, '+').replace(/_/g, '/');
  const padding = (4 - (base64.length % 4)) % 4;
  return base64 + '='.repeat(padding);
};

// Decodes the payload of a JWT without verifying its signature.
// Returns null when the token is malformed.
export const decodeJwtPayload = (token: string): unknown => {
  const payload = token.split('.')[1];
  if (!payload) {
    return null;
  }
  try {
    const binary = atob(base64UrlToBase64(payload));
    const bytes = Uint8Array.from(binary, (char) => char.charCodeAt(0));
    return JSON.parse(new TextDecoder().decode(bytes));
  } catch {
    return null;
  }
};

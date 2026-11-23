// Short date for tables: dd/mm/aaaa, without the time, in the browser's time zone.
// Detail views keep the full date and time (toLocaleString).
export const formatDate = (isoDate: string): string => {
  const date = new Date(isoDate);
  const day = String(date.getDate()).padStart(2, '0');
  const month = String(date.getMonth() + 1).padStart(2, '0');
  return `${day}/${month}/${date.getFullYear()}`;
};

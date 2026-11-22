export interface Notification {
  id: number;
  message: string;
}

export interface NotificationsContextValue {
  notifications: Notification[];
  notify: (message: string) => void;
  dismiss: (id: number) => void;
}

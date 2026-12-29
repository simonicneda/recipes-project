import { NotificationDTO } from './notification.model';

export function getNotificationLink(
  notification: NotificationDTO
): string | null {

  const targetId = notification.targetId;

  if (
    targetId == null ||
    !Number.isSafeInteger(targetId) ||
    targetId <= 0
  ) {
    return null;
  }

  switch (notification.targetType) {

    case 'REPORT':
      return `/my-reports/${targetId}`;

    case 'CATEGORY_PROPOSAL':
      return `/category-proposals/${targetId}`;

    case 'RECIPE':
      return `/recipes/${targetId}`;

    default:
      return null;
  }
}

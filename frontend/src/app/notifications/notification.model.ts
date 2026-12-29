export type NotificationTargetType =
  | 'REPORT'
  | 'CATEGORY_PROPOSAL'
  | 'RECIPE'
  | 'SHOPPING_LIST'
  | 'INGREDIENT';

export interface NotificationDTO {

  id: number;

  message: string;

  createdAt: string;

  read: boolean;

  targetType?: NotificationTargetType | null;

  targetId?: number | null;
}

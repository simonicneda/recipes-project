export type CategoryProposalStatus =
  | 'PENDING'
  | 'ACCEPTED'
  | 'REJECTED'
  | 'ALTERNATIVE';

export interface CategoryProposal {
  id: number;
  ingredientName: string;
  proposedName: string;
  explanation: string | null;
  author: string;
  status: CategoryProposalStatus;
  createdAt: string;
  alternativeCategory: string | null;
}

export interface CreateCategoryProposal {
  ingredientName: string;
  proposedName: string;
  explanation: string | null;
}

export interface CategoryDecision {
  status: Exclude<CategoryProposalStatus, 'PENDING'>;
  alternativeCategory?: string;
}

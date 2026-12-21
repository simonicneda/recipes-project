export type ReportStatus = 'NEW' | 'ACCEPTED' | 'REJECTED' | 'WITHDRAWN';
export type ReportContentType = 'RECIPE' | 'PHOTO' | 'COMMENT';
export type PhotoType = 'MAIN' | 'ADDITIONAL' | null;

export interface ReportDTO {
    id: number;
    reason: string;
    createdAt: string;
    status: ReportStatus;
    contentType: ReportContentType;
    contentId: number;
    photoType: PhotoType;
}

export interface CreateReportDTO {
    reason: string;
    reporterId: number;
    contentType: ReportContentType;
    contentId: number;
    photoType: PhotoType;
}
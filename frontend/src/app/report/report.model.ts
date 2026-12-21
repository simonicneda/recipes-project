export interface CreateReportDTO {
    reason: string;
    reporterId: number;
    contentType: 'RECIPE' | 'PHOTO' | 'COMMENT';
    contentId: number;
    photoType: string | null;
}
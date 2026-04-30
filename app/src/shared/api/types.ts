export type Difficulty = "BEGINNER" | "INTERMEDIATE" | "ADVANCED";

export type Category =
    | "General"
    | "Travel"
    | "Food"
    | "Business"
    | "Academic"
    | "Technology"
    | "Health"
    | "Sports";

export interface IPaginationInfo {
    page: number;
    size: number;
    totalElements: number;
    totalPages: number;
    last: boolean;
}

export type Difficulty = "BEGINNER" | "INTERMEDIATE" | "ADVANCED";

export type Category =
    | "GENERAL"
    | "TRAVEL"
    | "FOOD"
    | "BUSINESS"
    | "ACADEMIC"
    | "TECHNOLOGY"
    | "HEALTH"
    | "SPORTS";

export interface IPaginationInfo {
    page: number;
    size: number;
    totalElements: number;
    totalPages: number;
    last: boolean;
}

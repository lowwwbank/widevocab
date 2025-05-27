import type {ReactNode} from "react";

interface TabProps {
    value: string;
    key: string;
    children: ReactNode;
    isActive?: boolean;
    className?: string;
}


export const Tab = (
    {value, children, isActive, className}: TabProps
) => {
    return isActive && (
        <div
            role="tabpanel"
            id={`panel-${value}`}
            aria-labelledby={`tab-${value}`}
            className={className}
        >
            {children}
        </div>
    );
};
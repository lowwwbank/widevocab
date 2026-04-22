import {type FC, type ReactNode} from "react";

interface IProps {
    id?: string;
    title: string;
    children: ReactNode;
}

export const LegalSection: FC<IProps> = ({id, title, children}) => {
    return (
        <section id={id} className="mt-6 flex flex-col gap-3">
            <h2 className="text-[18px] sm:text-[20px] text-white leading-[1.3]">
                {title}
            </h2>
            <div className="flex flex-col gap-3 text-[14px] sm:text-[15px] leading-[1.6]">
                {children}
            </div>
        </section>
    );
};

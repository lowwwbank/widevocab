import {type FC, type ReactNode} from "react";
import {Link} from "react-router-dom";
import {NAVIGATION} from "@/const";

interface IProps {
    title: string;
    version: string;
    effectiveDate: string;
    children: ReactNode;
}

export const LegalLayout: FC<IProps> = ({title, version, effectiveDate, children}) => {
    return (
        <article className="w-full min-h-[100dvh] bg-[#1D1A1A]">
            <header
                className="w-full h-[60px] flex items-center px-5 sm:px-[123px] border-b border-[#303030]"
            >
                <Link
                    to={NAVIGATION.LK}
                    className="text-[16px] sm:text-[18px] text-white font-medium hover:opacity-85 transition-opacity"
                >
                    WideVocab
                </Link>
            </header>
            <main
                className="mx-auto max-w-[780px] px-5 sm:px-8 py-8 sm:py-12 text-[#E4E4E4]"
            >
                <h1 className="text-[24px] sm:text-[30px] text-white leading-[1.2] mb-4">
                    {title}
                </h1>
                <p className="text-[12px] text-[#606060] mb-8">
                    Версия {version} · Действует с {effectiveDate}
                </p>
                <div className="flex flex-col gap-3 text-[14px] sm:text-[15px] leading-[1.6]">
                    {children}
                </div>
                <footer className="mt-12 pt-6 border-t border-[#303030] flex flex-col sm:flex-row gap-3 sm:gap-5 text-[13px] text-[#A5A5A5]">
                    <Link to={NAVIGATION.PRIVACY_POLICY} className="hover:text-white transition-colors">
                        Политика обработки персональных данных
                    </Link>
                    <Link to={NAVIGATION.TERMS} className="hover:text-white transition-colors">
                        Пользовательское соглашение
                    </Link>
                    <Link to={NAVIGATION.LK} className="hover:text-white transition-colors">
                        На главную
                    </Link>
                </footer>
            </main>
        </article>
    );
};

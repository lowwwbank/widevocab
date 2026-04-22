import {Link} from "react-router-dom";
import {StudyLanguageSelect} from "./StudyLanguageSelect";
import {Account} from "./Account";

export const Header = () => {
    return (
        <header className={"container py-3 md:py-[11px] bg-[#1D1A1A]"}>
            <div className={"flex items-center justify-between gap-4"}>
                <Link to={"/"} className={"text-white text-lg sm:text-[20px] font-medium whitespace-nowrap"}>
                    WideVocab
                </Link>
                <div className={"flex items-center gap-2 sm:gap-5"}>
                    <StudyLanguageSelect />
                    <Account />
                </div>
            </div>
        </header>
    );
}

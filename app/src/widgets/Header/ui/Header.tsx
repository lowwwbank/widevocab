import {Link} from "react-router-dom";
import {LanguageSelect} from "./LanguageSelect.tsx";
import {Account} from "./Account.tsx";

export const Header = () => {
    return (
        <header className={"py-[11px]"}>
            <div className={"container flex justify-between"}>
                <Link to={"/"} className={"text-white text-[20px] flex items-center"}>
                    WideVocab
                </Link>
                <div className={"flex gap-x-[20px]"}>
                    <LanguageSelect />
                    <Account />
                </div>
            </div>
        </header>
    );
}
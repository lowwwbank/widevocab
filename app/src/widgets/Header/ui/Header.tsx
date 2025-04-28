import {LanguageSelect} from "./LanguageSelect.tsx";

export const Header = () => {
    return (
        <header className={"py-[11px]"}>
            <div className={"container flex justify-between"}>
                <div className={"text-white text-[12px]"}>
                    WideVocab
                </div>
                <div className={"flex gap-x-[20px]"}>
                    <LanguageSelect />
                    <div></div>
                </div>
            </div>
        </header>
    );
}
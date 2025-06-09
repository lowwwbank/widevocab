import {type ChangeEvent, useState} from "react";
import {cn} from "@heroui/react";
import {useDebounceCallback, useTranslate} from "@/shared/hooks";
import {apiService} from "@/shared/api";


export const FindOrAddWord = () => {
    const [inputValue, setInputValue] = useState('');
    const {translation} = useTranslate();

    const handleSearch = async (value: string) => {
        console.log('Отправка запроса с:', value);
        try {
            const result = await apiService.words.search(value);
            console.log({result});
        } catch (e: unknown) {
            console.log({e})
        }
    };

    const debouncedSearch = useDebounceCallback(handleSearch, 1000);
    const inputChangeHandler = (e: ChangeEvent<HTMLInputElement>) => {
        setInputValue(e.target.value);
        debouncedSearch(e.target.value);
    }

    return (
        <article className="w-2/5 min-h-full flex flex-col p-[25px]">
            <h1 className="mb-[15px] text-[20px] font-normal leading-[0.9em] text-white font-roboto">
                {translation['widget.FindOrAddWord.title']}
            </h1>
            <div className="flex flex-col gap-[15px] w-full">
                <div className="flex flex-col gap-[10px] w-full">
                    <div
                        className="flex items-center w-full border border-[#656565] transition-colors duration-200 hover:border-white rounded-[10px] px-[10px] py-[12px]"
                    >
                        <input
                            type="text"
                            placeholder={translation['widget.FindOrAddWord.field.word']}
                            onChange={inputChangeHandler}
                            className={cn(
                                "text-[14px] font-normal leading-[0.9em] font-roboto tracking-[-0.02em] w-full outline-none bg-transparent",
                                inputValue === '' ? 'text-[#606060]' : 'text-white'
                            )}
                        />
                    </div>
                    <p className={"text-[12px] font-normal leading-[0.9em] text-[#A5A5A5] font-roboto tracking-[-0.011em]"}>
                        {translation['widget.FindOrAddWord.resultSearch']}
                    </p>
                </div>
                <button className="flex items-center rounded-[10px] hover:bg-opacity-90 transition-all">
                    <span className={cn(
                        "text-[16px] font-normal leading-[19px] text-[#A5A5A5] font-roboto",
                        inputValue === '' ? 'text-[#A5A5A5]' : 'text-white'
                    )}>
                        {translation['widget.FindOrAddWord.addTranslation']} +
                    </span>
                </button>
            </div>
        </article>
    );
}
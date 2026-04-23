import {observer} from "mobx-react-lite";
import {useTranslate, useDictionary} from "@/shared/hooks";
import {CustomSelect} from "@/shared/ui";
import type {ISortDictionaryOption} from "@/entities/stores";

export const Sort = observer(() => {
    const {translation} = useTranslate();
    const {changeSortBy, sortBy, updateDictionaryWords} = useDictionary();

    const sortOptions = [
        {value: "newest", label: translation["widget.PersonalDictionary.sort.newFirst"]},
        {value: "oldest", label: translation["widget.PersonalDictionary.sort.newLast"]},
        {value: "az", label: translation["widget.PersonalDictionary.sort.fromAZ"]},
        {value: "za", label: translation["widget.PersonalDictionary.sort.fromZA"]},
    ];

    const handleSelect = async (value: string) => {
        changeSortBy(value as ISortDictionaryOption);
        await updateDictionaryWords();
    };

    return (
        <CustomSelect
            value={sortBy}
            options={sortOptions}
            onChange={handleSelect}
            className="min-w-[140px] sm:min-w-[180px]"
        />
    );
});

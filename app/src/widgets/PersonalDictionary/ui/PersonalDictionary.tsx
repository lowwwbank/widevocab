import cn from 'clsx';
import {useState, type FC} from 'react';
import {observer} from "mobx-react-lite";
import {SettingsIcon} from '@/shared/icons';
import {DeleteIcon, CheckIcon} from '@/shared/icons';
import {useTranslate} from "@/shared/hooks";
import {WordCard} from './Modal/WordCard';
import {Sort} from './Sort';

interface WordItem {
    russian: string;
    english: string;
    status: 'learned' | 'learning' | 'new';
}

const words: WordItem[] = [
    {russian: 'сожалеть', english: 'regret', status: 'learned'},
    {russian: 'подсказка', english: 'hint', status: 'learned'},
    {russian: 'заимствовать', english: 'borrow', status: 'learned'},
    {russian: 'приправа', english: 'seasoning', status: 'learned'},
    {russian: 'ущерб', english: 'damage', status: 'learned'},
    {russian: 'пушистый', english: 'furry', status: 'learning'},
    {russian: 'необработанный', english: 'raw', status: 'learning'},
    {russian: 'нацеленный', english: 'aiming', status: 'new'},
    {russian: 'прогноз', english: 'forecast', status: 'new'},
    {russian: 'слабый', english: 'weak', status: 'new'}
]

export const PersonalDictionary: FC = observer(() => {
    const [showModal, setShowModal] = useState(false);
    const [clickedCard, setClickedCard] = useState<WordItem | null>(null);
    const [clickedChooseButton, setClickedChooseButton] = useState<boolean>(false);
    const [checkAll, setCheckAll] = useState(false);
    const [checkedWords, setCheckedWords] = useState<WordItem[]>([]);
    const {translation} = useTranslate();
    const handleCardClick = (word: WordItem) => {
        setClickedCard(word);
        setShowModal(true);
    }

    const handleCheckWorld = (word: WordItem) => {
        setCheckAll(false);
        const w = words.find((w) => w.english === word.english);
        if (w) {
            setCheckedWords((prev) => {
                if (prev.includes(w)) {
                    return prev.filter((w) => w !== word)
                } else {
                    return [...prev, word]
                }
            })
        }
    }

    const handleCheckAll = () => {
        setCheckAll(!checkAll);
        if (checkAll) {
            setCheckedWords([]);
        } else {
            setCheckedWords([...words]);
        }
    }

    return (
        <article className='w-3/5 min-h-full rounded-[20px] bg-[#303030] p-[20px] m-[20px]'>
            <div className='flex flex-col'>
                <h1 className='text-[20px] text-white font-normal leading-[0.9em]'>
                    {translation['widget.PersonalDictionary.title']}
                </h1>
                <div
                    className={cn('h-[1px] bg-[#656565] opacity-70 mt-[15px] max-sm:mt-[15px]', clickedChooseButton && 'mb-[15px] max-sm:mb-0')}></div>
                <div className='flex flex-col'>
                    <div className='flex items-center justify-between w-full max-sm:flex-col-reverse'>
                        {clickedChooseButton
                            ? (
                                <div className="flex items-center gap-[5px] bg-[#3E3D3D] p-[10px] rounded-[10px]">
                                    <label className="relative cursor-pointer">
                                        <input
                                            type="checkbox"
                                            className="peer hidden"
                                            checked={checkAll}
                                            onChange={handleCheckAll}
                                        />
                                        <div
                                            className="w-[16px] h-[16px] rounded-[5px] border-[1px] border-white flex items-center justify-center"
                                        >
                                            <CheckIcon
                                                size={12}
                                                className={cn("text-white  transition-opacity duration-200", checkAll ? "opacity-100" : "opacity-0")}
                                            />
                                        </div>
                                    </label>
                                    <p className="text-[16px] text-white">Выбрать все</p>
                                    <DeleteIcon color="white" size={15}/>
                                </div>
                            )
                            : (
                                <div className='flex items-center gap-[5px] cursor-pointer'
                                     onClick={() => setClickedChooseButton(true)}>
                                    <SettingsIcon color='white'/>
                                    <span className='text-white text-[16px]'>
                                        {translation['widget.PersonalDictionary.selectWord']}
                                    </span>
                                </div>
                            )}

                        <Sort/>
                    </div>
                    <div className={cn('h-[1px] bg-[#656565] opacity-70 max-sm:mt-[15px]', clickedChooseButton && 'mt-[15px]')}></div>
                </div>

                <span className='text-[#606060] text-[12px] leading-[0.9em] tracking-[-1.1%] mt-[15px] mb-[15px]'>
                    У вас 710 слов в словаре

                </span>

                <div className='flex flex-col gap-[20px]'>
                    {words.map((word, index) => (
                        <div key={index} className='flex flex-col gap-[10px]'>
                            <div className='flex flex-row gap-[10px] justify-between'>
                                {clickedChooseButton && (
                                    <label className="relative cursor-pointer flex items-center">
                                        <input
                                            type="checkbox"
                                            className="peer hidden"
                                            checked={checkedWords.includes(word)}
                                            onChange={() => handleCheckWorld(word)}
                                        />
                                        <div
                                            className="w-[14px] h-[14px] rounded-[2px] border-[1px] border-white flex items-center justify-center">
                                            <CheckIcon size={12}
                                                       className={cn("text-white  transition-opacity duration-200", checkedWords.includes(word) ? "opacity-100" : "opacity-0")}/>
                                        </div>
                                    </label>
                                )}
                                <div className='flex items-center gap-[7px]' onClick={() => handleCardClick(word)}>
                                    <span className='text-white text-[16px]'>{word.english}</span>
                                    {word.status === 'learned' && (
                                        <svg
                                            width='24'
                                            height='24'
                                            viewBox='0 0 24 24'
                                            fill='none'
                                            xmlns='http://www.w3.org/2000/svg'
                                        >
                                            <path
                                                d='M12 22C17.5228 22 22 17.5228 22 12C22 6.47715 17.5228 2 12 2C6.47715 2 2 6.47715 2 12C2 17.5228 6.47715 22 12 22Z'
                                                stroke='#43A047'
                                                strokeWidth='1'
                                            />
                                            <path
                                                d='M8 12L11 15L16 10'
                                                stroke='#43A047'
                                                strokeWidth='1'
                                                strokeLinecap='round'
                                                strokeLinejoin='round'
                                            />
                                        </svg>
                                    )}
                                    {word.status === 'learning' && (
                                        <svg
                                            width={18}
                                            height={17}
                                            viewBox="0 0 18 17"
                                            fill="none"
                                            xmlns="http://www.w3.org/2000/svg"
                                            className="shrink-0"
                                        >
                                            <path
                                                d="M17 8.5C17 6.37827 16.1571 4.34344 14.6569 2.84315C13.1566 1.34285 11.1217 0.5 9 0.5C6.76351 0.508413 4.61686 1.38109 3.00889 2.93556L1 4.94444M1 4.94444V0.5M1 4.94444H5.44444M1 8.5C1 10.6217 1.84285 12.6566 3.34315 14.1569C4.84344 15.6571 6.87827 16.5 9 16.5C11.2365 16.4916 13.3831 15.6189 14.9911 14.0644L17 12.0556M17 12.0556H12.5556M17 12.0556V16.5"
                                                stroke="#43A047"
                                                strokeLinecap="round"
                                                strokeLinejoin="round"
                                            />
                                        </svg>
                                    )}
                                    {word.status === 'new' && (
                                        <svg
                                            width='24'
                                            height='24'
                                            viewBox='0 0 24 24'
                                            fill='none'
                                            xmlns='http://www.w3.org/2000/svg'
                                        >
                                            <path
                                                d='M12 22C17.5228 22 22 17.5228 22 12C22 6.47715 17.5228 2 12 2C6.47715 2 2 6.47715 2 12C2 17.5228 6.47715 22 12 22Z'
                                                stroke='#656565'
                                                strokeWidth='1'
                                            />
                                            <circle cx='12' cy='12' r='4' fill='#656565'/>
                                        </svg>
                                    )}
                                </div>
                                <div className='w-full border-dashed border-b border-[#515151]'></div>
                                <span className='text-[#E4E4E4] text-[16px]'>
                  {word.russian}
                </span>
                            </div>
                        </div>
                    ))}
                </div>

                <button
                    className='mt-[30px] flex items-center justify-center gap-[10px] py-[10px] border border-[#656565] rounded-[10px]'>
                    <span className='text-white text-[16px]'>Показать больше</span>
                </button>

                {showModal && (
                    <WordCard
                        isOpen={showModal}
                        word={clickedCard}
                        onClose={() => setShowModal(false)}
                    />
                )}
            </div>
        </article>
    );
});

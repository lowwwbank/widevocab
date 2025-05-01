import {FC, useEffect} from 'react';
import {motion, AnimatePresence} from 'framer-motion';
import {CheckIcon, CircleDotIcon, CloseIcon, RefreshIcon} from "@/shared/icons";

type ModalProps = {
    isOpen: boolean;
    onClose: () => void;
};

export const MoreDetails: FC<ModalProps> = ({isOpen, onClose}) => {
    useEffect(() => {
        if (isOpen) {
            document.body.style.overflow = 'hidden';
        } else {
            document.body.style.overflow = 'auto';
        }
        return () => {
            document.body.style.overflow = 'auto';
        };
    }, [isOpen]);
    return (
        <AnimatePresence>
            {isOpen && (
                <>
                    {/* Бэкдроп — ловит клик для закрытия */}
                    <motion.div
                        className="fixed inset-0 bg-white/15 z-40"
                        initial={{opacity: 0}}
                        animate={{opacity: 1}}
                        exit={{opacity: 0}}
                        onClick={onClose}
                    />
                    <motion.div
                        className="fixed top-1/2 left-1/2 transform -translate-x-1/2 -translate-y-1/2 shadow-xl z-50 rounded-xl bg-[#1D1A1A] w-[532px] max-h-[457px] p-[30px] overflow-hidden"
                        initial={{opacity: 0, scale: 0.95}}
                        animate={{opacity: 1, scale: 1}}
                        exit={{opacity: 0, scale: 0.95}}
                    >
                        <div className="w-full flex justify-end mb-[8px]">
                            <button
                                onClick={onClose}
                                className="ml-auto text-[#D1D1D1] cursor-pointer"
                            >
                                <CloseIcon />
                            </button>
                        </div>
                        <div className="relative scrollbar px-[30px] h-full w-full overflow-y-auto max-h-[378px]">
                            <div className="w-full">
                                <h2 className='text-[18px] text-white text-center'>Как организованы тренировки?</h2>
                                <p className='text-[14px] pt-[15px]'>
                                    Схема обучения новым словам основывается на <span className='text-green'>интервальном повторении</span> материала.
                                    Это метод, который помогает запоминать информацию более эффективно:
                                    слова повторяются в оптимальные интервалы, когда вероятность их забыть максимальна.
                                </p>
                                <div className='text-center text-[18px] text-white pt-[30px]'>
                                    Как это работает?
                                </div>
                                <img src="/image-how-organized.png" loading='lazy' alt='How it organized?'
                                     className='pt-[20px]'/>
                                <div className='flex flex-row items-center justify-center gap-[20px] pt-[10px]'>
                                    {[
                                        "Первое повторение происходит сразу после изучения слова",
                                        "Следующее — через 1 день, затем через 3, 7, 14 и так далее"
                                    ].map((text, index) => (
                                        <div key={index} className='relative w-[156px] h-[63px]'>
                                            <div className="w-0 h-0
                                                border-l-[12px] border-l-transparent
                                                border-r-[12px] border-r-transparent
                                                border-b-[20px] border-b-[#656565] absolute left-[15px] -top-[10px]" />
                                            <div className='rounded-[20px] py-[10px] px-[8px] bg-[#656565] text-[12px] leading-[14px]'>
                                                {text}
                                            </div>
                                        </div>
                                    ))}
                                </div>
                                <div className='text-[14px] text-[#D1D1D1] pt-[50px] sm:pt-[20px]'>
                                    Система автоматически подберет слова для повторения в заданные дни, что не
                                    только поможет вам лучше запомнить материал, но и избавит от лишнего стресса,
                                    связанного с процессом изучения.
                                </div>
                                <div>
                                    <p className='text-[18px] text-white text-center pt-[30px]'>Как отслеживать
                                        прогресс изучения слов?</p>
                                </div>
                                <div className='text-[14px] text-[#D1D1D1] pt-[20px]'>
                                    В нашем словаре каждое слово имеет статус, который помогает отслеживать процесс
                                    обучения:
                                </div>
                                {[
                                    {
                                        icon: <CheckIcon size={13} color={'#43A047'} />,
                                        text: 'Галочка: слово изучено или в стадии освоения. Вы можете переходить к новым вызовам!',
                                    },
                                    {
                                        icon: <RefreshIcon size={13} color={'#43A047'} />,
                                        text: 'Круглые стрелочки: слово нужно повторить, чтобы закрепить знания.',
                                    },
                                    {
                                        icon: <CircleDotIcon size={13} color={'#43A047'} />,
                                        text: 'Точка: новое слово, которое вы только что добавили. Уделите ему внимание.',
                                    },
                                ].map((item, index) => (
                                    <div key={index} className='flex flex-row gap-[10px] items-start pt-[20px]'>
                                        {item.icon}
                                        <div className='text-[14px] text-[#D1D1D1]'>{item.text}</div>
                                    </div>
                                ))}
                            </div>
                        </div>
                    </motion.div>
                </>
            )}
        </AnimatePresence>
    );
};
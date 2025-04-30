'use client'

import { useEffect, useState } from 'react'
import { Button } from '@/shared/ui'
import { Modal } from './modal/modal'
import { CheckIcon, RefreshIcon, CircleDotIcon } from '@/shared/icons'

export const LetsGetStarted = () => {
    const [isOpen, setOpen] = useState<boolean>(false)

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
        <article className={"rounded-[20px] w-3/5 bg-[#292929] min-h-[262px] text-white p-[25px] pr-[25px] md:pr-[45px]"}>
            <div className={"text-[25px] md:text-[30px]"}>
                Давайте начнем!
            </div>
            <div className="text-[13px] md:text-[16px] text-gray-2 pt-[10px] md:pt-[15px]">
                Мы выстроили схему обучения, которая позволит вам быстро и эффективно запоминать новые слова и фразы.
            </div>
            <div className='flex flex-col max-lg:gap-[20px] lg:flex-row lg:items-center lg:justify-between pt-[20px] md:pt-[40px] pb-[30px] md:pb-[60px]'>
                <div className='flex flex-col md:flex-row gap-[20px] md:gap-[25px]'>
                    <Button text={'Учить слова'} variant="colored"/>
                    <Button text={"Повторить слова"} variant="outlined"/>
                </div>
                <Button text={"Узнать подробнее"} variant="filled" onClick={() => setOpen(true)}/>
            </div>
            <div className='text-[14px] text-[#656565]'>Последняя тренировка 11.09.2024</div>
            <Modal isOpen={isOpen} onClose={() => setOpen(false)}>
                <p className='text-[18px] text-white text-center'>Как организованы тренировки?</p>
                <div>
                    <p className='text-[14px] pt-[15px]'>
                        Схема обучения новым словам основывается на <span className='text-green'>интервальном повторении</span> материала. 
                        Это метод, который помогает запоминать информацию более эффективно: 
                        слова повторяются в оптимальные интервалы, когда вероятность их забыть максимальна.
                    </p>
                    <div>
                        <div className='text-center text-[18px] text-white pt-[30px]'>
                            Как это работает?
                        </div>
                        <img src="/image-how-organized.png" loading='lazy' alt='How it organized?' className='pt-[20px]' />
                        <div className='flex flex-row items-center justify-center gap-[20px] pt-[10px]'>
                            <div className='relative w-[156px] h-[63px]'>
                                <div className="w-0 h-0 
                                    border-l-[12px] border-l-transparent
                                    border-r-[12px] border-r-transparent
                                    border-b-[20px] border-b-[#656565] absolute left-[15px] -top-[10px]" />
                                <div className='rounded-[20px] py-[10px] px-[8px] bg-[#656565] text-[12px] leading-[14px]'>
                                    Первое повторение происходит сразу после изучения слова
                                </div>
                            </div>
                            <div className='relative w-[156px] h-[63px]'>
                                <div className="w-0 h-0 
                                    border-l-[12px] border-l-transparent
                                    border-r-[12px] border-r-transparent
                                    border-b-[20px] border-b-[#656565] absolute left-[15px] -top-[10px]" />
                                <div className='rounded-[20px] py-[10px] px-[8px] bg-[#656565] text-[12px] leading-[14px]'>
                                    Следующее — через 1 день, затем через 3, 7, 14 и так далее
                                </div>
                            </div>
                        </div>
                        <div className='text-[14px] text-[#D1D1D1] pt-[50px] sm:pt-[20px]'>
                            Система автоматически подберет слова для повторения в заданные дни, что не только поможет вам лучше запомнить материал, но и избавит от лишнего стресса, связанного с процессом изучения.
                        </div>
                        <div>
                            <p className='text-[18px] text-white text-center pt-[30px]'>Как отслеживать прогресс изучения слов?</p>
                        </div>
                        <div className='text-[14px] text-[#D1D1D1] pt-[20px]'>
                            В нашем словаре каждое слово имеет статус, который помогает отслеживать процесс обучения:
                        </div>
                        <div className='flex flex-row gap-[10px] items-center'>
                            <CheckIcon size={13} color={'#43A047'}/>
                            <div className='text-[14px] text-[#D1D1D1] pt-[20px]'>Галочка: слово изучено или в стадии освоения. Вы можете переходить к новым вызовам!</div>
                        </div>
                        <div className='flex flex-row gap-[10px] items-center'>
                            <RefreshIcon size={13} color={'#43A047'}/>
                            <div className='text-[14px] text-[#D1D1D1] pt-[20px]'>Круглые стрелочки: слово нужно повторить, чтобы закрепить знания.</div>
                        </div>
                        <div className='flex flex-row gap-[10px] items-center'>
                            <CircleDotIcon size={13} color={'#43A047'}/>
                            <div className='text-[14px] text-[#D1D1D1] pt-[20px]'>Точка: новое слово, которое вы только что добавили. Уделите ему внимание.</div>
                        </div>
                    </div>
                </div>
            </Modal>
        </article>
    );
}
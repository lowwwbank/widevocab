import {useState} from 'react'
import {Button} from '@/shared/ui'
import {MoreDetails} from './Modal'

export const LetsGetStarted = () => {
    const [isOpen, setOpen] = useState<boolean>(false);
    return (
        <article
            className={"rounded-[20px] w-3/5 bg-[#292929] min-h-[262px] text-white p-[25px] pr-[25px] md:pr-[45px]"}
        >
            <div className={"text-[25px] md:text-[30px]"}>
                Давайте начнем!
            </div>
            <div className="text-[13px] md:text-[16px] text-gray-2 pt-[10px] md:pt-[15px]">
                Мы выстроили схему обучения, которая позволит вам быстро и эффективно запоминать новые слова и фразы.
            </div>
            <div
                className='flex flex-col max-lg:gap-[20px] lg:flex-row lg:items-center lg:justify-between pt-[20px] md:pt-[40px] pb-[30px] md:pb-[60px]'>
                <div className='flex flex-col md:flex-row gap-[20px] md:gap-[25px]'>
                    <Button text={'Учить слова'} variant="colored"/>
                    <Button text={"Повторить слова"} variant="outlined"/>
                </div>
                <Button text={"Узнать подробнее"} variant="filled" onClick={() => setOpen(true)}/>
            </div>
            <div className='text-[14px] text-[#656565]'>Последняя тренировка 11.09.2024</div>
            <MoreDetails isOpen={isOpen} onClose={() => setOpen(false)}/>
        </article>
    );
}
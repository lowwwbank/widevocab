import { CircularProgress } from './ProgressBar/progressBar'

export const WordStudyStatus = () => {
    const percentage = 73
    
    return (
        <article className={"rounded-[20px] px-[45px] py-[25px] w-2/5 bg-[#292929] min-h-[262px]"}>
            <div className={"w-full flex items-center justify-center text-center text-[15px] sm:text-[20px] text-white"}>
                Статус изучения слов
            </div>
            <div className={"w-full flex items-center justify-center text-center text-[22px] text-white pt-[15px]"}>
                5/10
            </div>
            <div className='flex justify-center items-center'>
                <CircularProgress percentage={percentage} />
            </div>
            <div className={"w-full flex items-center justify-center text-center text-[12px] sm:text-[14px] text-gray-2 pt-[5px]"}>
                Изучено сегодня
            </div>
            <div className={"w-full text-center text-gray-2 flex gap-[10px] md:gap-[30px] justify-between items-center pt-[10px] md:pt-[25px] md:flex-row flex-col"}>
                <div>
                    <p className="text-[15px] sm:text-[18px]">710</p>
                    <p className="text-[12px] sm:text-[14px]">В словаре</p>
                </div>
                <div>
                    <p className="text-[15px] sm:text-[18px]">201</p>
                    <p className="text-[12px] sm:text-[14px]">Всего выучили</p>
                </div>
                <div>
                    <p className="text-[15px] sm:text-[18px]">5</p>
                    <p className="text-[12px] sm:text-[14px]">Ср. темп в день</p>
                </div>
            </div>
        </article>
    );
}
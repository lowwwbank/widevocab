import {observer} from "mobx-react-lite";
import {useStudyStatus, useTranslate} from "@/shared/hooks";
import {CircularProgress} from './ProgressBar'


export const WordStudyStatus = observer(() => {
    const {translation, isLoaded: isLoadedTranslation} = useTranslate();
    const {status} = useStudyStatus();
    if (!status) return;
    const {dailyWordGoal, learnedWordsToday, totalInDictionary, totalLearned, averagePacePerDay} = status;
    const isLoaded = isLoadedTranslation;
    const percentage = Math.round(learnedWordsToday / dailyWordGoal * 100);
    return isLoaded &&  (
        <article className={"rounded-[20px] px-[45px] py-[25px] w-2/5 bg-[#292929] min-h-[262px]"}>
            <div
                className={"w-full flex items-center justify-center text-center text-[15px] sm:text-[20px] text-white"}
            >
                {translation["widget.WordStudyStatus.title"]}
            </div>
            <div className={"w-full flex items-center justify-center text-center text-[22px] text-white pt-[15px]"}>
                {learnedWordsToday}/{dailyWordGoal}
            </div>
            <div className='flex justify-center items-center'>
                <CircularProgress percentage={percentage}/>
            </div>
            <div
                className={"w-full flex items-center justify-center text-center text-[12px] sm:text-[14px] text-gray-2 pt-[5px]"}
            >
                {translation["widget.WordStudyStatus.studiedToday"]}
            </div>
            <div
                className={"w-full text-center text-gray-2 flex gap-[10px] md:gap-[30px] justify-between items-center pt-[10px] md:pt-[25px] md:flex-row flex-col"}
            >
                <div>
                    <p className="text-[15px] sm:text-[18px]">{totalInDictionary}</p>
                    <p className="text-[12px] sm:text-[14px] min-w-[64px]">
                        {translation["widget.WordStudyStatus.inDictionary"]}
                    </p>
                </div>
                <div>
                    <p className="text-[15px] sm:text-[18px]">{totalLearned}</p>
                    <p className="text-[12px] sm:text-[14px] min-w-[95px]">
                        {translation["widget.WordStudyStatus.totalLearned"]}
                    </p>
                </div>
                <div>
                    <p className="text-[15px] sm:text-[18px]">{averagePacePerDay}</p>
                    <p className="text-[12px] sm:text-[14px] min-w-[100px]">
                        {translation["widget.WordStudyStatus.AvgPacePerDay"]}
                    </p>
                </div>
            </div>
        </article>
    );
});
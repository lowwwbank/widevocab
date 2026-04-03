import {observer} from "mobx-react-lite";
import {cn} from "@heroui/react";
import {useStudyStatus, useTranslate} from "@/shared/hooks";
import {CircularProgress} from "./ProgressBar";

export const WordStudyStatus = observer(() => {
    const {translation, isLoaded: isLoadedTranslation} = useTranslate();
    const {status} = useStudyStatus();

    if (!status) return null;

    const {
        dailyWordGoal,
        learnedWordsToday,
        totalInDictionary,
        totalLearned,
        averagePacePerDay
    } = status;

    const rawPercentage = Math.round(learnedWordsToday / dailyWordGoal * 100);
    const isGoalReached = rawPercentage >= 100;
    const displayPercentage = Math.min(rawPercentage, 100);

    return isLoadedTranslation && (
        <article className={cn(
            "rounded-[12px] md:rounded-[20px]",
            "px-[20px] xs:px-[30px] xl:px-[45px]",
            "py-[15px] sm:py-[25px]",
            "min-w-[300px] w-full xl:w-2/5 sm:min-w-[420px]",
            "bg-[#292929]",
            "min-h-[200px] sm:min-h-[262px]"
        )}>
            <div className={cn(
                "w-full flex items-center justify-center text-center",
                "text-[14px] sm:text-[15px] md:text-[20px]",
                "text-white"
            )}>
                {translation["widget.WordStudyStatus.title"]}
            </div>

            <div className={cn(
                "w-full flex items-center justify-center text-center",
                "text-[18px] sm:text-[22px]",
                "text-white",
                "pt-[10px] sm:pt-[15px]"
            )}>
                {learnedWordsToday}/{dailyWordGoal}
            </div>

            <div className="flex justify-center items-center">
                <CircularProgress percentage={displayPercentage} isGoalReached={isGoalReached}/>
            </div>

            <div className={cn(
                "w-full flex items-center justify-center text-center",
                "text-[11px] xs:text-[12px] sm:text-[14px]",
                "text-gray-2 pt-[5px]"
            )}>
                {translation["widget.WordStudyStatus.studiedToday"]}
            </div>

            <div className={cn(
                "w-full text-center text-gray-2",
                "flex flex-wrap xs:flex-row",
                "gap-[10px] sm:gap-[15px] md:gap-[30px]",
                "justify-between items-center",
                "pt-[10px] sm:pt-[15px] md:pt-[25px]"
            )}>
                <div className="flex-1 min-w-[60px]">
                    <p className="text-[14px] sm:text-[15px] md:text-[18px]">
                        {totalInDictionary}
                    </p>
                    <p className="text-[11px] xs:text-[12px] sm:text-[14px]">
                        {translation["widget.WordStudyStatus.inDictionary"]}
                    </p>
                </div>

                <div className="flex-1 min-w-[80px]">
                    <p className="text-[14px] sm:text-[15px] md:text-[18px]">
                        {totalLearned}
                    </p>
                    <p className="text-[11px] xs:text-[12px] sm:text-[14px]">
                        {translation["widget.WordStudyStatus.totalLearned"]}
                    </p>
                </div>

                <div className="flex-1 min-w-[90px]">
                    <p className="text-[14px] sm:text-[15px] md:text-[18px]">
                        {averagePacePerDay}
                    </p>
                    <p className="text-[11px] xs:text-[12px] sm:text-[14px]">
                        {translation["widget.WordStudyStatus.AvgPacePerDay"]}
                    </p>
                </div>
            </div>
        </article>
    );
});
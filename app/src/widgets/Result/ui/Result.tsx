import {type FC, useEffect} from "react";
import {observer} from "mobx-react-lite";
import {useNavigate} from "react-router-dom";
import {NAVIGATION} from "@/const";
import type {IStudyScreenResult} from "@/entities/stores";
import {useAllStore, useDictionary, useErrors, useLeaderboard, useStudyStatus, useTranslate} from "@/shared/hooks";
import {Button} from "@/shared/ui";
import {ResultHero} from "./ResultHero";
import {ResultSummaryCard} from "./ResultSummaryCard";
import {ResultXpBreakdown} from "./ResultXpBreakdown";

interface IScreenProps {
    props: IStudyScreenResult;
    mainStore: "studyStore" | "studyRepeatStore";
}

export const Result: FC<IScreenProps> = observer(({props, mainStore}) => {
    const {translation} = useTranslate();
    const {errorWrapper, handlerError} = useErrors();
    const navigate = useNavigate();
    const {newScreen} = useAllStore(mainStore);
    const {updateDictionaryWords} = useDictionary();
    const {getStatus} = useStudyStatus();
    const {fetchMiniCard} = useLeaderboard();

    const handleGoToHome = () => navigate(NAVIGATION.LK);

    const handleGoToNew = async () => {
        await errorWrapper(() => updateDictionaryWords(), "dictionary");
        await errorWrapper(() => getStatus(), "study-status");
        await errorWrapper(() => newScreen(), "Result_newScreen");
    };

    useEffect(() => {
        void fetchMiniCard();
        return handlerError((error) => {
            navigate(error.status === "403" ? NAVIGATION.AUTH : NAVIGATION.ERROR);
        }, ["Result_newScreen"]);
    }, []);

    return (
        <div
            className="flex-1 bg-center bg-cover flex justify-center items-center text-[#FFFFFF] px-4 sm:px-0 py-6 sm:py-10"
            style={{backgroundImage: `url(/background_result.png)`}}
        >
            <div className="flex flex-col gap-[16px] sm:gap-[20px] w-full sm:w-[90%] md:w-[520px]">
                <ResultHero resultState={props.resultState} />
                <ResultSummaryCard
                    earnedXp={props.earnedXp}
                    wordsCount={props.wordsCount}
                    perfectWordsCount={props.perfectWordsCount}
                    cleanWordsCount={props.cleanWordsCount}
                    acceptableWordsCount={props.acceptableWordsCount}
                    dirtyWordsCount={props.dirtyWordsCount}
                />
                <ResultXpBreakdown items={props.xpBreakdown} />
                <div className="flex flex-col gap-y-[15px] w-full">
                    <Button
                        text={translation["widget.Result.button.new"]}
                        variant="colored"
                        className="w-full h-[48px] sm:h-[48px]"
                        onClick={handleGoToNew}
                    />
                    <Button
                        text={translation["widget.Result.button.goMain"]}
                        variant="outlined"
                        className="w-full h-[48px] sm:h-[48px]"
                        onClick={handleGoToHome}
                    />
                </div>
            </div>
        </div>
    );
});

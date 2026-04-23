import {type FC, useEffect} from "react";
import {useNavigate} from "react-router-dom";
import {NAVIGATION} from "@/const";
import type {IStudyScreenResult} from "@/entities/stores";
import {useAllStore, useDictionary, useErrors, useLeaderboard, useStudyStatus, useTranslate} from "@/shared/hooks";
import {Button} from "@/shared/ui";
import {ResultEarnedXp} from "./ResultEarnedXp";


interface IScreenProps {
    props: IStudyScreenResult;
    mainStore: "studyStore" | "studyRepeatStore";
}

export const Result:FC<IScreenProps> = ({props, mainStore}) => {
    const {translation} = useTranslate();
    const {errorWrapper, handlerError} = useErrors();
    const navigate = useNavigate();
    const {newScreen} = useAllStore(mainStore);
    const {updateDictionaryWords} = useDictionary();
    const {getStatus} = useStudyStatus();
    const {fetchMiniCard} = useLeaderboard();

    const handleGoToHome = () => navigate(NAVIGATION.LK);

    const handleGoToNew = async () => {
        await errorWrapper(()=> (
            updateDictionaryWords()
        ), "dictionary");
        await errorWrapper(()=> (
            getStatus()
        ), "study-status");

        await errorWrapper(()=> (
            newScreen()
        ), "Result_newScreen");
    }
    useEffect(()=> {
        void fetchMiniCard();
        return handlerError((error)=> {
            navigate(error.status === "403"? NAVIGATION.AUTH: NAVIGATION.ERROR);
        }, ["Result_newScreen"]);
    }, []);
    return (
        <div className="min-h-[500px] sm:min-h-[600px] md:min-h-[724px] bg-center bg-cover flex justify-center items-center text-[#FFFFFF] px-4 sm:px-0" style={{backgroundImage:`url(/background_result.png)`}}>
            <div className={"flex flex-col gap-[20px] sm:gap-[30px] w-full sm:w-[90%] md:w-[468px]"}>
                <div className={"w-full flex justify-center"}>
                    <img src={"/like.png"} className={"w-[80px] h-[80px] sm:w-[104px] sm:h-[104px]"} alt={props.motivationalPhrase}/>
                </div>
                <div className={"flex flex-col gap-y-[10px] text-center"}>
                    <h1 className={"text-[24px] sm:text-[30px] leading-[0.9]"}>{props.title}</h1>
                    <p className={"text-[16px] sm:text-[20px] leading-[0.9]"}>{props.motivationalPhrase}</p>
                </div>
                <ResultEarnedXp
                    earnedXp={props.earnedXp ?? 0}
                    perfectBonus={props.perfectBonus ?? false}
                />
                <div className={"flex flex-col gap-y-[15px] w-full"}>
                    <Button text={translation["widget.Result.button.new"]} variant={"colored"} className={"w-full "} onClick={handleGoToNew} />
                    <Button text={translation["widget.Result.button.goMain"]} variant={"outlined"} className={"w-full "} onClick={handleGoToHome} />
                </div>
            </div>
        </div>
    );
}
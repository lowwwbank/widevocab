import {type ChangeEvent, type FC, useCallback, useEffect, useRef, useState} from "react";
import {useNavigate} from "react-router-dom";
import {motion} from "framer-motion";
import {NAVIGATION} from "@/const";
import type {IStudyScreenListenWord} from "@/entities/stores";
import {CloseIcon, ListenIcon} from "@/shared/icons";
import {ProgressBar} from "@/shared/ui";
import {useStudy, useTranslate} from "@/shared/hooks";
import {cn} from "@heroui/react";

const NUM_BARS = 20;

interface IScreenProps {
    props: IStudyScreenListenWord;
    checkAnswer: (audioId: string, text: string) => Promise<{ status: boolean }>;
    onClose: ()=> void;
}

export const ListenWord: FC<IScreenProps> = ({props, checkAnswer, onClose}) => {
    const navigate = useNavigate();
    const {translation} = useTranslate();
    const {newScreen} = useStudy();
    const [currentIndex, setCurrentIndex] = useState(0);
    const [bars, setBars] = useState<number[]>([]);
    const [progress, setProgress] = useState(0);
    const [audio, setAudio] = useState<HTMLAudioElement | null>(null);
    const [inputValue, setInputValue] = useState("");
    const animationRef = useRef<number>();
    const [checkStatus, setCheckStatus] = useState<boolean | null>(null);
    const {exercises} = props;

    const updateProgress = () => {
        if (!audio) return;
        const current = audio.currentTime;
        const duration = audio.duration || 1;
        const progress = Math.ceil((current / duration)*NUM_BARS);
        setProgress(progress/NUM_BARS);
        animationRef.current = requestAnimationFrame(updateProgress);
    };

    useEffect(() => {
        const randomHeights = Array.from({length: NUM_BARS}, () => Math.random() * 1.5 + 0.5);
        setBars(randomHeights);
    }, []);

    const handleClose = useCallback(() => {
        navigate(NAVIGATION.LK);
        onClose();
    }, [navigate]);

    useEffect(() => {
        if (!audio) return;

        const handlePlay = () => {
            if (animationRef.current){
                cancelAnimationFrame(animationRef.current);
            }
            console.log("handlePlay")
            animationRef.current = requestAnimationFrame(updateProgress);
        };

        const handlePauseEnd = () => {
            if (animationRef.current){
                cancelAnimationFrame(animationRef.current);
            }
        };

        audio.addEventListener('play', handlePlay);
        audio.addEventListener('pause', handlePauseEnd);
        audio.addEventListener('ended', handlePauseEnd);

        return () => {
            audio.removeEventListener('play', handlePlay);
            audio.removeEventListener('pause', handlePauseEnd);
            audio.removeEventListener('ended', handlePauseEnd);
            if (animationRef.current){
                cancelAnimationFrame(animationRef.current);
            }
        };
    }, [audio]);

    const playWordAudio = useCallback(() => {
        const currentAudioSrc = exercises[currentIndex]?.audio;
        if (!currentAudioSrc) return;
        const audio = new Audio(currentAudioSrc);
        audio.addEventListener('canplaythrough', async () => {
            await audio.play();
        }, { once: true });
        setAudio(audio)
        audio.addEventListener('error', (e) => {
            console.error('Ошибка загрузки аудио', e);
        });
    }, [exercises, currentIndex]);

    const handleInputChange = (e: ChangeEvent<HTMLInputElement>) =>  (
        setInputValue(e.target.value)
    );
    const handleCheck = useCallback(async ()=> {
        const {status} = await checkAnswer(exercises[currentIndex].audioId, inputValue);
        setCheckStatus(status);
        setTimeout(() => {
            setCheckStatus(null);
            setInputValue("");
            if (currentIndex === exercises.length - 1) {
                newScreen().then();
            }
            setCurrentIndex((prevState) => prevState + 1);
        }, 2000);
    }, [inputValue, currentIndex]);

    return (
        <div className="pt-[20px] pb-[70px]">
            <button
                className="absolute right-[25px] top-[25px] cursor-pointer"
                onClick={handleClose}
                aria-label="Close"
            >
                <CloseIcon size={12} className={"text-[#D1D1D1]"}/>
            </button>

            <div className={"mt-[20px] w-[70%] mx-auto"}>
                <ProgressBar
                    current={currentIndex}
                    total={exercises.length}
                    isError={checkStatus === false}
                />
            </div>

            <div className="mt-[20px] flex flex-col items-center gap-4">
                <span className="text-[#d1d1d1] text-[16px] leading-[1.2]">
                    {checkStatus === null
                        ? translation["widget.ListenWord.title"]
                        : checkStatus
                            ? (<span className={"text-[#43A047]"}>{translation["common.correct"]}</span>)
                            : (<span className={"text-[#FF6F61]"}>{translation["common.error"]}</span>)
                    }
                </span>
                <div className={cn(
                    "w-[70%] h-[376px] bg-[#3f3f3f] rounded-[20px] flex items-center justify-center border",
                    (checkStatus === null) ? "border-[#3f3f3f]" : checkStatus ? "border-[#43A047]" : "border-[#FF6F61]"
                )}
                >
                    <div className="flex flex-col items-center gap-[10px]">
                        <button
                            onClick={playWordAudio}
                            className="pl-[3px] w-[41px] h-[41px] flex items-center justify-center bg-[#515151] rounded-full cursor-pointer hover:bg-[#7C7C7C] transition-colors"
                            aria-label="Play pronunciation"
                        >
                            <ListenIcon className={"text-white"} width={21} height={17}/>
                        </button>

                        <div 
                            className="flex items-center justify-center gap-[3px] h-[50px] cursor-pointer"
                            onClick={async (e) => {
                                if (!audio || !audio.duration) return;
                                const rect = (e.currentTarget as HTMLDivElement).getBoundingClientRect();
                                const clickX = e.clientX - rect.left;
                                const percent = Math.min(Math.max(clickX / rect.width, 0), 1);
                                audio.currentTime = percent * audio.duration;
                                if (audio.paused) {
                                    await audio.play();
                                }
                            }}                        
                        
                        
                        >
                            {bars.map((scale, i) => {
                                const activeIndex = Math.floor(progress * NUM_BARS);
                                const isActive = i <= activeIndex;
                                return (
                                    <motion.div
                                        key={i}
                                        className="w-[6px] rounded"
                                        animate={{
                                            scaleY: scale,
                                            backgroundColor: isActive ? "#F1F1F1" : "#515151",
                                        }}
                                        transition={{duration: 0.1}}
                                        style={{originY: 0.5, height: "20px"}}
                                    />
                                );
                            })}
                        </div>
                    </div>
                </div>
                <div className="flex flex-col w-[70%] mt-4 gap-[15px] max-w-[468px]">
                    <div className="relative w-full">
                        <input 
                            type="text"
                            value={inputValue}
                            onChange={handleInputChange}
                            placeholder={translation["widget.ListenWord.placeholder"]}
                            className={cn(
                                "w-full h-[67px] px-[15px] pt-[15px] pb-[39px] rounded-[10px] border bg-transparent text-white  text-[14px] leading-[13px] outline-none",
                                (checkStatus === null) ? "border-[#d1d1d1] placeholder-[#606060]" : checkStatus ? "border-[#43A047] placeholder-[#43A047]" : "border-[#FF6F61] placeholder-[#FF6F61]"
                            )}
                        />
                    </div>
                    <button
                        onClick={handleCheck}
                        className="w-full h-[40px] bg-[#43A047] disabled:bg-[#3f3f3f] active:bg-[#5CC85D] rounded-[10px] text-[#FFFFFF] disabled:text-[#a5a5a5] text-[16px] leading-[19px] disabled cursor-pointer hover:bg-[#43A047] transition-colors"
                        disabled={inputValue.length === 0}
                    >
                        {translation['common.check']}
                    </button>
                </div>
            </div>
        </div>
    )
}
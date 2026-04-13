import {type FC} from "react";
import {useNavigate} from "react-router-dom";
import {cn} from "@heroui/react";
import {NAVIGATION} from "@/const";
import {useTranslate} from "@/shared/hooks";
import {Button} from "@/shared/ui";
import {Header} from "@/widgets";

interface IProps {
    variant: "study" | "repeat";
}

export const EmptyStudyScreen: FC<IProps> = ({variant}) => {
    const navigate = useNavigate();
    const {translation} = useTranslate();

    const isStudy = variant === "study";

    const title = isStudy
        ? translation["widget.emptyStudy.title"]
        : translation["widget.emptyRepeat.title"];

    const description = isStudy
        ? translation["widget.emptyStudy.description"]
        : translation["widget.emptyRepeat.description"];

    return (
        <div className="w-full h-full bg-[#1D1A1A] min-h-[100dvh]">
            <div className="w-full pt-[20px] mb-[20px]">
                <Header />
            </div>
            <div className="flex justify-center items-center" style={{minHeight: "calc(100vh - 200px)"}}>
                <div className={cn(
                    "flex flex-col items-center gap-[20px] sm:gap-[30px]",
                    "bg-[#292929] rounded-[12px] sm:rounded-[20px]",
                    "p-5 sm:p-[40px] md:p-[60px]",
                    "w-[calc(100%-32px)] sm:w-[468px]"
                )}>
                    <img
                        src="/rocket.png"
                        className="w-[60px] h-[60px] sm:w-[80px] sm:h-[80px]"
                        alt=""
                    />

                    <div className="flex flex-col gap-[10px] text-center">
                        <h1 className="text-white text-[24px] sm:text-[30px] leading-[0.9]">
                            {title}
                        </h1>
                        <p className="text-[#E4E4E4] text-[14px] sm:text-[16px]">
                            {description}
                        </p>
                    </div>

                    <div className="flex flex-col gap-y-[15px] w-full">
                        {isStudy ? (
                            <Button
                                text={translation["widget.emptyStudy.button"]}
                                variant="colored"
                                className="w-full"
                                onClick={() => navigate(NAVIGATION.LK)}
                            />
                        ) : (
                            <>
                                <Button
                                    text={translation["widget.emptyRepeat.button.study"]}
                                    variant="colored"
                                    className="w-full"
                                    onClick={() => navigate(NAVIGATION.STUDY)}
                                />
                                <Button
                                    text={translation["widget.emptyRepeat.button.home"]}
                                    variant="outlined"
                                    className="w-full"
                                    onClick={() => navigate(NAVIGATION.LK)}
                                />
                            </>
                        )}
                    </div>
                </div>
            </div>
        </div>
    );
};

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
        <div className="w-full h-full bg-[#1D1A1A] min-h-screen">
            <div className="w-full pt-[20px] mb-[20px]">
                <Header />
            </div>
            <div className="flex justify-center items-center" style={{minHeight: "calc(100vh - 200px)"}}>
                <div className={cn(
                    "flex flex-col items-center gap-[30px]",
                    "bg-[#292929] rounded-[20px]",
                    "p-[40px] sm:p-[60px]",
                    "max-w-[500px] w-[90%]"
                )}>
                    <img
                        src="/rocket.png"
                        className="w-[80px] h-[80px]"
                        alt=""
                    />

                    <div className="flex flex-col gap-[10px] text-center">
                        <h1 className="text-white text-[24px] sm:text-[28px] font-semibold leading-tight">
                            {title}
                        </h1>
                        <p className="text-[#A5A5A5] text-[14px] sm:text-[16px]">
                            {description}
                        </p>
                    </div>

                    <div className="flex flex-col gap-[12px] w-full">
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

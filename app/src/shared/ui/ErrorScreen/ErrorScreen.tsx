import {type ReactNode} from "react";
import {resolveErrorScreenText} from "./translations";
import styles from "./styles.module.css";

interface ErrorScreenProps {
    action: ReactNode;
}

export const ErrorScreen = ({action}: ErrorScreenProps) => {
    const text = resolveErrorScreenText();
    return (
        <div className="container flex flex-col items-center justify-center min-h-screen bg-[#1d1a1a]">
            <div className={styles.main}>
                <div className="relative z-10 flex flex-col items-center justify-center max-w-[539px] space-y-8 px-4">
                    <div className="flex flex-col items-center space-y-6 sm:space-y-8">
                        <h1 className="text-[48px] sm:text-[80px] font-normal text-white leading-[1] sm:leading-[72px]">Oops!</h1>
                        <div className="flex flex-col items-center space-y-2">
                            <p className="text-xl sm:text-2xl text-white text-center">{text.title}</p>
                            <p className="text-base sm:text-lg text-[#e4e4e4] text-center">{text.description}</p>
                        </div>
                    </div>
                    {action}
                </div>
            </div>
        </div>
    );
};

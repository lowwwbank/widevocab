import {Link} from "react-router-dom";
import styles from "./styles.module.css";

export const ErrorPage = () => {
    return (
        <div className="container flex flex-col items-center justify-center min-h-screen bg-[#1d1a1a]">
            <div className={styles.main}>

                <div className="relative z-10 flex flex-col items-center justify-center max-w-[539px] space-y-8 px-4">
                    <div className="flex flex-col items-center space-y-6 sm:space-y-8">
                        <h1 className="text-[48px] sm:text-[80px] font-normal text-white leading-[1] sm:leading-[72px]">Oops!</h1>
                        <div className="flex flex-col items-center space-y-2">
                            <p className="text-xl sm:text-2xl text-white text-center">Произошла ошибка, страница не загружена.</p>
                            <p className="text-sm sm:text-base text-[#e4e4e4] text-center">Приносим свои извинения, вы можете
                                вернуться на главную страницу.</p>
                        </div>
                    </div>
                    <Link
                        to="/"
                        className="px-[14px] py-[10px] flex items-center justify-center rounded-[10px] text-[16px] transition-all duration-300 cursor-pointer w-full sm:w-[170px] h-[44px] sm:h-[39px] bg-[#F96443] text-white hover:bg-[#ff7f50]"
                    >
                        Главная страница
                    </Link>
                </div>
            </div>
        </div>
    );
};
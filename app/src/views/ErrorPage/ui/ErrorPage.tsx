import {Link} from "react-router-dom";
import {ErrorScreen, resolveErrorScreenText} from "@/shared/ui";
import {NAVIGATION} from "@/const";

export const ErrorPage = () => {
    const text = resolveErrorScreenText();
    return (
        <ErrorScreen
            action={
                <Link
                    to={NAVIGATION.LK}
                    className="px-[14px] py-[10px] flex items-center justify-center rounded-[10px] text-[16px] transition-all duration-300 cursor-pointer w-full sm:w-[170px] h-[44px] sm:h-[39px] bg-[#F96443] text-white hover:bg-[#ff7f50]"
                >
                    {text.homeButton}
                </Link>
            }
        />
    );
};

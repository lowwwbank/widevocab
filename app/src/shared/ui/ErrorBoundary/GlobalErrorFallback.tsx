import {ErrorScreen, resolveErrorScreenText} from "../ErrorScreen";

export const GlobalErrorFallback = () => {
    const text = resolveErrorScreenText();
    return (
        <ErrorScreen
            action={
                <button
                    type="button"
                    onClick={() => window.location.assign("/")}
                    className="px-[14px] py-[10px] flex items-center justify-center rounded-[10px] text-[16px] transition-all duration-300 cursor-pointer w-full sm:w-[170px] h-[44px] sm:h-[39px] bg-[#F96443] text-white hover:bg-[#ff7f50]"
                >
                    {text.homeButton}
                </button>
            }
        />
    );
};

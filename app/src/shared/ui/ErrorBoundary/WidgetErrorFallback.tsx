import {observer} from "mobx-react-lite";
import {type FallbackProps} from "react-error-boundary";
import {WarningIcon} from "@/shared/icons";
import {useTranslate} from "@/shared/hooks";

export const WidgetErrorFallback = observer(({resetErrorBoundary}: FallbackProps) => {
    const {translation} = useTranslate();
    const failed = translation["widget.errorBoundary.failed"] ?? "Что-то пошло не так";
    const retry = translation["widget.errorBoundary.retry"] ?? "Повторить";
    return (
        <div className="w-full flex flex-col items-center justify-center gap-3 rounded-[12px] bg-[#292929] py-8 px-5 text-center">
            <WarningIcon size={32} className="text-[#F96443]"/>
            <p className="text-[15px] sm:text-[16px] text-[#A5A5A5] leading-[1.4]">{failed}</p>
            <button
                type="button"
                onClick={resetErrorBoundary}
                className="px-4 py-2 rounded-[10px] border border-[#656565] text-[13px] text-white transition-colors duration-150 hover:border-[#A5A5A5] cursor-pointer"
            >
                {retry}
            </button>
        </div>
    );
});

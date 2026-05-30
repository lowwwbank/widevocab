import {ErrorBoundary} from "react-error-boundary";
import {WidgetErrorFallback} from "@/shared/ui";
import {
    FindOrAddWord,
    Header,
    HelloUser,
    LeaderboardPreview,
    LetsGetStarted,
    PersonalDictionary,
    WordSetPreview,
    WordStudyStatus
} from "@/widgets";
import {LeagueUpModal} from "@/widgets/Leaderboard";

export const MainLKPage = () => (
    <div className={"w-full h-full bg-[#1D1A1A]"}>
        <div className={"w-full pt-[20px] mb-[20px]"}>
            <Header/>
        </div>
        <HelloUser/>
        <div className={"w-full my-[20px]"}>
            <div className={"container flex flex-col xl:flex-row gap-[20px]"}>
                <WordStudyStatus/>
                <LetsGetStarted/>
            </div>
        </div>
        <div className={"w-full mb-[20px]"}>
            <ErrorBoundary fallbackRender={(fallbackProps) => (
                <section className="w-full">
                    <div className="container">
                        <WidgetErrorFallback {...fallbackProps}/>
                    </div>
                </section>
            )}>
                <LeaderboardPreview/>
            </ErrorBoundary>
        </div>
        <div className={"w-full mb-[20px]"}>
            <ErrorBoundary fallbackRender={(fallbackProps) => (
                <section className="w-full">
                    <div className="container">
                        <WidgetErrorFallback {...fallbackProps}/>
                    </div>
                </section>
            )}>
                <WordSetPreview/>
            </ErrorBoundary>
        </div>
        <div className={"w-full pb-[20px]"}>
            <div className={"container"}>
                <div className={"flex flex-col-reverse lg:flex-row gap-[20px] bg-[#292929] rounded-[12px] sm:rounded-[20px] min-h-0 sm:min-h-[688px]"}>
                    <FindOrAddWord/>
                    <PersonalDictionary/>
                </div>
            </div>
        </div>
        <LeagueUpModal/>
    </div>
);
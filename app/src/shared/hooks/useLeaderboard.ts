import {stores} from "@/entities/stores";


export const useLeaderboard = () => {
    const {
        leaderboardStore: {
            leaderboard,
            miniCard,
            leagues,
            loading,
            fetchLeaderboard,
            fetchMiniCard,
            fetchLeagues,
            markNotificationSeen,
            reset,
        },
    } = stores;
    return ({
        leaderboard,
        miniCard,
        leagues,
        loading,
        fetchLeaderboard,
        fetchMiniCard,
        fetchLeagues,
        markNotificationSeen,
        reset,
    });
}

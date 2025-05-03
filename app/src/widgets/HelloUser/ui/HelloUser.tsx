import {useProfile} from "@/shared/hooks";

export const HelloUser = () => {
    const {profile, isLoaded: isLoadedProfile} = useProfile();
    return (
        <article>
            <div className={"container rounded-[20px] h-[245px] bg-cover bg-center overflow-hidden"} style={{backgroundImage: "url('/bg-helloUser.png')"}}>
                <div className={"sm:mt-[100px] mt-[75px] ml-[25px] sm:ml-[50px] sm:mb-[50px] mb-[25px]"}>
                    <h1 className={"text-white text-[50px] sm:text-[60px] sm:leading-[60px] leading-[50px]"}>
                        {isLoadedProfile? `Hello, ${profile?.name}`: "Hello!"}
                    </h1>
                    <p className={"text-gray-2 text-[30px] leading-[30px] sm:text-[38px] sm:leading-[38px]"}>
                        How are you doing today?
                    </p>
                </div>
            </div>
        </article>
    );
}
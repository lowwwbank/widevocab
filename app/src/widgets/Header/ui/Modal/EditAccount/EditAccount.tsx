import {type FC, useEffect, useState} from "react";
import {CloseIcon} from "@/shared/icons";
import {useProfile, useTranslate} from "@/shared/hooks";
import {apiService} from "@/shared/api";
import {Button} from "@/shared/ui";
import {emailValidator, validatePassword} from "../../../helpers/utils";
import {EmailInput} from "./EmailInput";
import {NameInput} from "./NameInput";
import {PasswordInput} from "./PasswordInput";
import {ProfileImage} from "./ProfileImage";


interface IProps {
    onClose: () => void;
}

export const EditAccount: FC<IProps> = ({onClose}) => {
    const {translation, currentLang} = useTranslate();
    const {profile} = useProfile();
    const [name, setName] = useState("");
    const [defaultName, setDefaultName] = useState("");
    const [email, setEmail] = useState("");
    const [defaultEmail, setDefaultEmail] = useState("")
    const [password, setPassword] = useState<string>("");
    const [isDisabled, setIsDisabled] = useState(false);
    const [error, setError] = useState<string | null>(null);
    useEffect(() => {
        if (!profile) return;
        setName(profile.name);
        setDefaultName(profile.name);
        setEmail(profile.email);
        setDefaultEmail(profile.email);
        setError(null);
    }, [profile]);

    useEffect(() => {
        let disable = false;
        setError(null);
        try {
            if (password.length > 0) {
                validatePassword(password);
            }
            if (email !== defaultEmail && !emailValidator(email)) {
                disable = true;
            }
            if ((name !== defaultName) && (name.length === 0)) {
                disable = true;
            }
            if ((name === defaultName) && (email === defaultEmail) && password === "") {
                disable = true;
            }
        } catch (e) {
            disable = true;
        } finally {
            setIsDisabled(disable);
        }
    }, [password, email, name]);

    const handlerSave = async () => {
        try {
            const data: Record<string, string> = {
                selectLang: profile?.selectedLang || currentLang || "ru"
            };
            if (name !== defaultName) {
                data["name"] = name;
            }
            if (email !== defaultEmail) {
                data["email"] = email;
            }
            if (password) {
                data["password"] = password;
            }
            try {
                const response = await apiService.profile.editProfile(data);
                if (response.ok) {
                    setDefaultEmail(email);
                    setDefaultName(name);
                    setPassword("")
                }
                console.log({response});
            } catch (e: unknown) {
                setError(String(e))
            }
        } catch (e: unknown) {
            setError(String(e))
        }
    }
    const onImageUpload = async (file: File) => {
        await apiService.profile.uploadAvatar(file);
    }

    return (
        <article
            className="w-[440px] p-[40px] bg-[#1D1A1A] rounded-[20px] relative text-white top-0 right-0"
        >
            <div className="flex justify-between items-center mb-[30px]">
                <div className="text-white text-[20px] leading-[0.9]">
                    {translation["account.edit"]}
                </div>
                <button
                    className="text-white cursor-pointer"
                    onClick={onClose}
                >
                    <CloseIcon/>
                </button>
            </div>
            <div className={"flex flex-col gap-[30px]"}>
                <div className={"flex justify-center"}>
                    <ProfileImage onImageUpload={onImageUpload}/>
                </div>
                <div className={"flex flex-col gap-[12px]"}>
                    <EmailInput value={email} setValue={setEmail} defaultValue={defaultEmail}/>
                    <NameInput value={name} setValue={setName} defaultValue={defaultName}/>
                    <PasswordInput value={password} setValue={setPassword}/>
                </div>
                <Button
                    text={"Сохранить"}
                    variant={"colored"}
                    className={"w-full"}
                    onClick={handlerSave}
                    disabled={isDisabled}
                />
            </div>
            {error && (
                <div className={"text-[#FF6F61]"}>
                    {error}
                </div>
            )}
        </article>
    );
}
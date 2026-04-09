import {type FC, useEffect, useState} from "react";
import {CloseIcon} from "@/shared/icons";
import {useErrors, useProfile, useTranslate} from "@/shared/hooks";
import {apiService} from "@/shared/api";
import {Button} from "@/shared/ui";
import {emailValidator, validatePassword} from "../../../helpers/utils";
import {EmailInput} from "./EmailInput";
import {NameInput} from "./NameInput";
import {PasswordInput} from "./PasswordInput";
import {ProfileImage} from "./ProfileImage";
import {NAVIGATION} from "@/const.ts";
import {useNavigate} from "react-router-dom";


interface IProps {
    onClose: () => void;
}

export const EditAccount: FC<IProps> = ({onClose}) => {
    const {translation, currentLang, changeLang} = useTranslate();
    const {profile, newProfile} = useProfile();
    const {errorWrapper, handlerError} = useErrors();
    const [name, setName] = useState("");
    const [defaultName, setDefaultName] = useState("");
    const [email, setEmail] = useState("");
    const [defaultEmail, setDefaultEmail] = useState("")
    const [password, setPassword] = useState<string>("");
    const [lang, setLang] = useState<string>("ru");
    const [defaultLang, setDefaultLang] = useState<string>("ru");
    const [isDisabled, setIsDisabled] = useState(false);
    const [error, setError] = useState<string | null>(null);
    const navigate = useNavigate();

    useEffect(() => {
        if (!profile) return;
        setName(profile.name);
        setDefaultName(profile.name);
        setEmail(profile.email);
        setDefaultEmail(profile.email);
        const initialLang = profile?.selectedLang || currentLang || "ru";
        setLang(initialLang);
        setDefaultLang(initialLang);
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
            if ((name === defaultName) && (email === defaultEmail) && password === "" && lang === defaultLang) {
                disable = true;
            }
        } catch (e) {
            disable = true;
        } finally {
            setIsDisabled(disable);
        }
    }, [password, email, name, lang, defaultLang]);

    const handlerSave = async () => {
        const data: Record<string, string> = {
            selectLang: lang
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
        const response = await errorWrapper(() => (
            apiService.profile.editProfile(data)
        ), "editAccount_editProfile");

        if (response?.ok) {
            if (email !== defaultEmail || password) {
                navigate(NAVIGATION.AUTH);
                return;
            }
            await newProfile();
            if (lang !== defaultLang) {
                await changeLang(lang);
            }
            setDefaultEmail(email);
            setDefaultName(name);
            setDefaultLang(lang);
            setPassword("");
        }
    }
    const onImageUpload = async (file: File) => {
        await errorWrapper(() => (
            apiService.profile.uploadAvatar(file)
        ), "editAccount_imageUpload");
    }
    useEffect(() => {
        return handlerError((error)=> {
            if (error.status === "403") {
                navigate(NAVIGATION.AUTH);
            } else {
                setError(error.message)
            }
        }, ["editAccount_imageUpload"]);
    }, []);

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
                    <div className="flex flex-col gap-2">
                        <label className="text-[12px] text-[#A5A5A5]">
                            {translation["account.edit.language"]}
                        </label>
                        <select
                            value={lang}
                            onChange={(e) => setLang(e.target.value)}
                            className="w-full px-2.5 py-2.5 rounded-[10px] border border-[#656565] bg-[#292929] text-[14px] text-white outline-none cursor-pointer appearance-none"
                        >
                            <option value="ru">🇷🇺 Русский</option>
                            <option value="en">🇬🇧 English</option>
                        </select>
                    </div>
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
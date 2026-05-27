import {type FC, useEffect, useMemo, useState} from "react";
import {observer} from "mobx-react-lite";
import {CloseIcon, FlagRuIcon, FlagGbIcon} from "@/shared/icons";
import {useErrors, useProfile, useTranslate, usePasswordValidation} from "@/shared/hooks";
import {apiService} from "@/shared/api";
import {Button, CustomSelect, PasswordChecklist, LangOption} from "@/shared/ui";
import {emailValidator} from "../../../helpers/utils";
import {EmailInput} from "./EmailInput";
import {NameInput} from "./NameInput";
import {PasswordInput} from "./PasswordInput";
import {ProfileImage} from "./ProfileImage";
import {NAVIGATION} from "@/const.ts";
import {useNavigate} from "react-router-dom";


interface IProps {
    onClose: () => void;
}

export const EditAccount: FC<IProps> = observer(({onClose}) => {
    const {translation, currentLang} = useTranslate();
    const {profile, newProfile, changeNativeLanguage} = useProfile();
    const {errorWrapper, handlerError} = useErrors();
    const [name, setName] = useState("");
    const [defaultName, setDefaultName] = useState("");
    const [email, setEmail] = useState("");
    const [defaultEmail, setDefaultEmail] = useState("")
    const [password, setPassword] = useState<string>("");
    const [passwordTouched, setPasswordTouched] = useState(false);
    const [lang, setLang] = useState<string>("ru");
    const [defaultLang, setDefaultLang] = useState<string>("ru");
    const [error, setError] = useState<string | null>(null);
    const [saving, setSaving] = useState(false);
    const navigate = useNavigate();
    const {checks, isValid: isPasswordValid} = usePasswordValidation(password);

    const isDisabled = useMemo(() => {
        const passwordInvalid = password.length > 0 && !isPasswordValid;
        const emailInvalid = email !== defaultEmail && !emailValidator(email);
        const nameInvalid = name !== defaultName && name.length === 0;
        const nothingChanged = name === defaultName && email === defaultEmail && password === "" && lang === defaultLang;
        return passwordInvalid || emailInvalid || nameInvalid || nothingChanged;
    }, [password, isPasswordValid, email, defaultEmail, name, defaultName, lang, defaultLang]);

    useEffect(() => {
        if (!profile) return;
        setName(profile.name);
        setDefaultName(profile.name);
        setEmail(profile.email);
        setDefaultEmail(profile.email);
        const initialLang = profile?.nativeLanguage || currentLang || "ru";
        setLang(initialLang);
        setDefaultLang(initialLang);
        setError(null);
    }, [profile]);

    useEffect(() => {
        setError(null);
    }, [password, email, name, lang]);

    const handlerSave = async () => {
        if (saving) return;
        setSaving(true);
        try {
            if (lang !== defaultLang) {
                await changeNativeLanguage(lang);
            }

            const data: Record<string, string> = {};
            if (name !== defaultName) {
                data["name"] = name;
            }
            if (email !== defaultEmail) {
                data["email"] = email;
            }
            if (password) {
                data["password"] = password;
            }

            if (Object.keys(data).length === 0) {
                setDefaultLang(lang);
                return;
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
                setDefaultEmail(email);
                setDefaultName(name);
                setDefaultLang(lang);
                setPassword("");
                setPasswordTouched(false);
            }
        } finally {
            setSaving(false);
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
            className="w-full sm:w-[440px] p-5 sm:p-[40px] bg-[#1D1A1A] rounded-[12px] sm:rounded-[20px] relative text-white"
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
                    <PasswordInput
                        value={password}
                        setValue={setPassword}
                        onBlur={() => setPasswordTouched(true)}
                    />
                    {passwordTouched && password.length > 0 && !isPasswordValid && (
                        <PasswordChecklist checks={checks} translations={translation}/>
                    )}
                    <CustomSelect
                        value={lang}
                        onChange={setLang}
                        label={translation["account.edit.language"]}
                        options={[
                            {value: "ru", label: <LangOption flag={<FlagRuIcon/>} text="Русский"/>},
                            {value: "en", label: <LangOption flag={<FlagGbIcon/>} text="English"/>},
                        ]}
                    />
                </div>
                <Button
                    text={translation["account.edit.save"]}
                    variant={"colored"}
                    className={"w-full"}
                    onClick={handlerSave}
                    disabled={isDisabled}
                    loading={saving}
                />
            </div>
            {error && (
                <div className={"text-[#FF6F61]"}>
                    {error}
                </div>
            )}
        </article>
    );
});
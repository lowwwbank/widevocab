import { type ChangeEvent, type FC, useRef, useState } from "react";
import { PenIcon } from "@/shared/icons";
import { useProfile } from "@/shared/hooks";

interface ProfileImageProps {
    onImageUpload: (file: File) => Promise<void>;
}

const MAX_FILE_SIZE = 5 * 1024 * 1024; // 5 MB

export const ProfileImage: FC<ProfileImageProps> = ({ onImageUpload }) => {
    const { profile, newProfile} = useProfile();
    const [tempImage, setTempImage] = useState<string | null>(null);
    const [isLoading, setIsLoading] = useState(false);
    const [error, setError] = useState<string | null>(null);
    const fileInputRef = useRef<HTMLInputElement>(null);

    const handleImageUpload = async (e: ChangeEvent<HTMLInputElement>) => {
        const file = e.target.files?.[0];
        if (!file) return;
        setError(null);

        if (!file.type.startsWith("image/")) {
            setError("Формат файла не поддерживается (JPEG, PNG)");
            return;
        }

        if (file.size > MAX_FILE_SIZE) {
            setError("Размер файла слишком большой (макс. 5 МБ)");
            return;
        }

        setIsLoading(true);

        try {
            const reader = new FileReader();
            reader.onloadend = () => {
                setTempImage(reader.result as string);
            };
            reader.readAsDataURL(file);

            await onImageUpload(file);
            await newProfile();
        } catch (err) {
            console.error("Ошибка загрузки изображения:", err);
            setError("Произошла ошибка при загрузке изображения");
            setTempImage(null);
        } finally {
            setIsLoading(false);
        }
    };

    const triggerFileInput = () => {
        fileInputRef.current?.click();
    };

    return (
        <div className="flex flex-col items-center gap-2">
            <div className="relative cursor-pointer w-fit" onClick={triggerFileInput}>
                <input
                    ref={fileInputRef}
                    type="file"
                    accept="image/*"
                    onChange={handleImageUpload}
                    className="hidden"
                />

                <div className="relative">
                    <div className="w-[100px] h-[100px]  rounded-full flex items-center justify-center text-[43px] leading-[1.5] overflow-hidden">
                        {isLoading ? (
                            <div className="w-full h-full flex items-center justify-center bg-[#9265A9]">
                                <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-white"></div>
                            </div>
                        ) : tempImage ? (
                            <img
                                src={tempImage}
                                className="w-full h-full object-cover"
                                alt="Uploaded profile preview"
                            />
                        ) : profile?.avatarUrl ? (
                            <img
                                src={profile.avatarUrl}
                                className="w-full h-full object-cover"
                                alt="Profile photo"
                            />
                        ) : (
                            <div className="w-full h-full flex justify-center items-center bg-[#9265A9] text-white select-none">
                                {profile?.name?.[0] || ""}
                            </div>
                        )}
                    </div>

                    <div className="w-[35px] h-[35px] absolute bottom-0 right-0 bg-[#656565] rounded-full p-1 flex justify-center items-center">
                        <PenIcon />
                    </div>
                </div>
            </div>
            {error && (
                <p className="text-[#FF6F61] text-sm text-center">{error}</p>
            )}
        </div>
    );
};
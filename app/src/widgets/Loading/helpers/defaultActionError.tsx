import {useEffect} from "react";
import {useNavigate} from "react-router-dom";
import {NAVIGATION} from "@/const.ts";
import {useErrors} from "@/shared/hooks";
import type {IErrorType} from "@/entities/stores";

export const defaultActionError = (listTypeError: IErrorType[]) => {
    const {handlerError} = useErrors();
    const navigate = useNavigate();
    useEffect(() => {
        return handlerError((error) => {
            return (
                error.status === "403"
                    ? navigate(NAVIGATION.AUTH)
                    : navigate(NAVIGATION.ERROR)
            );
        }, listTypeError);
    }, []);
}
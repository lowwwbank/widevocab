import {useEffect} from "react";
import {useNavigate} from "react-router-dom";
import {NAVIGATION} from "@/const.ts";
import {useErrors} from "@/shared/hooks";
import type {IAlarmError, IErrorType} from "@/entities/stores";

export const defaultActionError = (listTypeError: IErrorType[]) => {
    const {subscribeError, unsubscribeError} = useErrors();
    const navigate = useNavigate();
    const actionError = (error: IAlarmError) => {
        console.log("actionError", {error})
        return (
            error.status === "403"
                ? navigate(NAVIGATION.AUTH)
                : navigate(NAVIGATION.ERROR)
        );
    }
    useEffect(() => {
        subscribeError("*", actionError, "profile")
        listTypeError.forEach((type) => (
            subscribeError("*", actionError, type)
        ))

        return () => {
            listTypeError.forEach((type) => (
                unsubscribeError("*", actionError, type)
            ))
        }
    }, [])
}
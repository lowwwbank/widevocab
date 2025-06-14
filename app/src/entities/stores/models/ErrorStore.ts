import {makeAutoObservable} from "mobx";
import type {IErrorHandler, IErrorType, IAlarmError, IError} from "../helpers/types";
import type {RootStores} from "./stores";
import {isAxiosError} from "axios";

export class ErrorStore {
    rootStores: RootStores;
    public errors: IAlarmError[] = [];
    private subscribers: Map<string, IErrorHandler[]> = new Map();


    constructor(rootStores: RootStores) {
        this.rootStores = rootStores;
        makeAutoObservable(this, {
            rootStores: false
        });
        this.addError = this.addError.bind(this);
        this.clearErrors = this.clearErrors.bind(this);
        this.subscribe = this.subscribe.bind(this);
        this.unsubscribe = this.unsubscribe.bind(this);
        this.errorWrapper = this.errorWrapper.bind(this);
        this.handlerError = this.handlerError.bind(this);
    }

    private getSubscriptionKey(status: string, errorType?: IErrorType): string {
        return `${status}_${errorType || "any"}`;
    }

    private notifySubscribers(key: string, error: IAlarmError) {
        const handlers = this.subscribers.get(key);
        if (handlers) {
            handlers.forEach((h) => h(error));
        }
    }

    subscribe(
        status: string, // "*" for any status
        handler: IErrorHandler,
        errorType?: IErrorType
    ) {
        const key = this.getSubscriptionKey(status, errorType);
        if (!this.subscribers.has(key)) {
            this.subscribers.set(key, []);
        }
        this.subscribers.get(key)?.push(handler);
    }

    unsubscribe(status: string, handler: IErrorHandler, errorType?: IErrorType) {
        const key = this.getSubscriptionKey(status, errorType);
        const handlers = this.subscribers.get(key);
        if (handlers) {
            this.subscribers.set(key, handlers.filter((h) => h !== handler));
        }
    }
    handlerError(actionError: (error: IAlarmError)=> void,  listTypeError: IErrorType[]) {
        listTypeError.forEach((type) => (
            this.subscribe("*", actionError, type)
        ));

        return () => {
            listTypeError.forEach((type) => (
               this.unsubscribe("*", actionError, type)
            ));
        }
    }

    addError(error: IError) {
        if (!error) return;

        this.errors.push(error);
        const {status = "*", errorType} = error;

        if (errorType) {
            // 1. Точное совпадение статуса и типа
            const specificKey = this.getSubscriptionKey(status, errorType);
            this.notifySubscribers(specificKey, error);

            // 2. Любой статус, но конкретный тип
            const anyStatusSpecificTypeKey = this.getSubscriptionKey("*", errorType);
            this.notifySubscribers(anyStatusSpecificTypeKey, error);
        }

        // 3. Конкретный статус, любой тип
        const statusAnyTypeKey = this.getSubscriptionKey(status);
        this.notifySubscribers(statusAnyTypeKey, error);

        // 4. Любой статус, любой тип
        const anyKey = this.getSubscriptionKey("*");
        this.notifySubscribers(anyKey, error);
    }

    async errorWrapper<T>(fn: () => Promise<T>, errorType: IErrorType): Promise<T | undefined> {
        try {
            return await fn();
        } catch (e: unknown) {
            if (isAxiosError(e)) {
                this.addError({
                    message: e.response?.data.errorMessage || e.message,
                    status: String(e.status),
                    errorType
                });
            }
            return undefined;
        }
    }

    clearErrors() {
        this.errors = [];
    }

}
import {makeAutoObservable} from "mobx";
import {IErrorHandler, IErrorType, IAlarmError, IError} from "../helpers/types";
import type {RootStores} from "./stores";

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
    }

    private getSubscriptionKey(status: string, errorType?: IErrorType): string {
        return `${status}_${errorType || "any"}`;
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
    addError(error: IError) {
        if (!error) return;

        this.errors.push(error);

        const { status = "*", errorType } = error;

        // 1. Specific status + specific errorType
        if (errorType) {
            const specificKey = this.getSubscriptionKey(status, errorType);
            this.subscribers.get(specificKey)?.forEach((h) => h(error));
        }

        // 2. Specific status + any errorType
        const statusKey = this.getSubscriptionKey(status);
        this.subscribers.get(statusKey)?.forEach((h) => h(error));

        // 3. Any status + specific errorType (only if status is "*")
        if (status === "*" && errorType) {
            const anyStatusKey = this.getSubscriptionKey("*", errorType);
            this.subscribers.get(anyStatusKey)?.forEach((h) => h(error));
        }

        // 4. Any status + any errorType
        const anyKey = this.getSubscriptionKey("*");
        this.subscribers.get(anyKey)?.forEach((h) => h(error));
    }

    clearErrors() {
        this.errors = [];
    }

}
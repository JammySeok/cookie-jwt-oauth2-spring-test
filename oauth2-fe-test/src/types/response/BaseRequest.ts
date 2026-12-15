export interface baseRequest<T> {
    code: string;
    message: string;
    data: T;
}
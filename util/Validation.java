package util;

import exception.ValidationException;

@FunctionalInterface
// <String> - ye interface, String values ke saath kam krega
// T (placeholder or a generic type)- it can be String, int, double
public interface Validation<T> {
    void validate(T value) throws ValidationException;
}
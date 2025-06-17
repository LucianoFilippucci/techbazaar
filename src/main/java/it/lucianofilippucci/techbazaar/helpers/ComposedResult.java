package it.lucianofilippucci.techbazaar.helpers;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ComposedResult<T> {
    T result;
    boolean success;
    int statusCode;
    int errorCode;
}

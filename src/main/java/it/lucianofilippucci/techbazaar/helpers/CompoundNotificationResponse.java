package it.lucianofilippucci.techbazaar.helpers;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CompoundNotificationResponse<T> {
    private String receiverName;

    private T data;
}

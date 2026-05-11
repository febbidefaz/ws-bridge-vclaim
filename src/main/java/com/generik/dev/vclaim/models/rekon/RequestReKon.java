package com.generik.dev.vclaim.models.rekon;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RequestReKon<T> {
	private T t_suratkontrol;
}

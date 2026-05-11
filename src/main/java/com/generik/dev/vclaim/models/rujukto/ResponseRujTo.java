package com.generik.dev.vclaim.models.rujukto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class ResponseRujTo<T> {
	private T rujukan;
}

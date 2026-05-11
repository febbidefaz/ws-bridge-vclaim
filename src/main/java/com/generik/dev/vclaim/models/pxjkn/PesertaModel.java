package com.generik.dev.vclaim.models.pxjkn;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PesertaModel<T> {
	private T peserta;
}

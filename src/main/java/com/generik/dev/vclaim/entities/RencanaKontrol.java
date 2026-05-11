package com.generik.dev.vclaim.entities;
import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Table(value = "BPJSRENCANAKONTROL")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RencanaKontrol {
	@Id
	private Long id;
	private String noSukon;
	private LocalDate TglSukon;
	private LocalDate TglTerbit;
	private String poli;
	private String dokter;
	private String Nama;

}

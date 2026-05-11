package com.generik.dev.vclaim.entities;

import java.time.LocalDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Table(value = "BPJSRUJUKAN")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Rujukan {
	@Id
	private Long id;
	private String nama;	
	private String nik;
	private String nokartu;
	private LocalDate tgllahir;
	private String keluhan;
	private String nokunjungan;
	private String polirujukan;
	private String kodediagnosa;
	private String namadiagnosa;
	private LocalDate tglkunjungan;
}

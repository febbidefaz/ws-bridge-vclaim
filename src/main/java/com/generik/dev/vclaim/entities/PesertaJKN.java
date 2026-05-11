package com.generik.dev.vclaim.entities;

import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Table(value="PESERTAJKN")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PesertaJKN {
	@Id
	private Long id;
	private String noKartu;
	private String nik;
	private String nama;
	private String pisa;
	private String sex;
	private LocalDate tglLahir;
	private String kodeStatus;
	private String ketStatus;
	private String noMr;
	private String noTelepon;
	private String kodeJnsPeserta;
	private String ketJnsPeserta;
	private String hakKelas;
	private String ketHakKelas;
}

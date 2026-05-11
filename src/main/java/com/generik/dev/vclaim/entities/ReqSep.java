package com.generik.dev.vclaim.entities;

import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Table(value = "RequestSep")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReqSep {
	@Id
	private Long id;
	private String noKartu;
	private LocalDate tglSep;
	private String ppkPelayanan;
	private String jnsPelayanan;
	private String klsRawatHak;
	private String klsRawatNaik;
	private String pembiayaan;
	private String penanggungJawab;
	@Column(value = "NOMR")
	private String noMR;
	private String asalRujukan;
	private LocalDate tglRujukan;
	private String noRujukan;
	private String ppkRujukan;
	private String catatan;
	private String diagAwal;
	private String poliTujuan;
	private String poliEksekutif;
	private String cob;
	private String katarak;
	private String lakaLantas;
	@Column(value = "NOLP")
	private String noLP;
	private LocalDate tglKejadian;
	private String keterangan;
	private String suplesi;
	private String noSepSuplesi;
	private String kdPropinsi;
	private String kdKabupaten;
	private String kdKecamatan;
	private String tujuanKunj;
	private String flagProcedure;
	private String kdPenunjang;
	private String assesmentPel;
	private String noSurat;
	@Column(value = "KODEDPJP")
	private String kodeDPJP;
	private String dpjpLayan;
	private String noTelp;
	@Column(value = "usr")
	private String user;
}

package com.generik.dev.vclaim.entities;



import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Table(value = "REFERRALPXLIST")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReferralPxList {
	@Id
	private Long id;
	private String noKunj;
	private LocalDate tglKunj;
	private String diag;
	private String diagNama;
	private String provKode;
	private String provNama;	
	private String kodePelay;
	private String namaPelay;		
	private String noKartu;
	private String nik;
	private String namaPx;
	private String pisa;
	private String sex;	
	private String poliRuj;
    private String stKode;
    private String stKeter;
    private String plafonKlas;
    private LocalDate tglLahir;
    private String noTelp;	
    private String asalFaskes;
}

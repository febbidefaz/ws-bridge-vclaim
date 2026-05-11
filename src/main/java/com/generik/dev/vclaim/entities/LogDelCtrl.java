package com.generik.dev.vclaim.entities;

import java.time.LocalDateTime;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Table(value = "LOGDELCTRL")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LogDelCtrl {
	 @Id
	 private Long id;
	 private String aksi;
	 private String noSuratKontrol;
	 private LocalDateTime waktu;
	 private String status;
	 private String keterangan;
	 private String payload;
	 private String responseData;
	 private LocalDateTime createdAt;
	 private String userName;
	}	
	


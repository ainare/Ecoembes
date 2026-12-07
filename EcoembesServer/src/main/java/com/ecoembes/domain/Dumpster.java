package com.ecoembes.domain;


import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "dumpsters")
public class Dumpster {

	@Id
	private String id;

	private String address;
	private String postalCode;
	private Integer initialCapacity;


	protected Dumpster() {
	}

	public Dumpster(String id, String address, String postalCode, Integer initialCapacity) {
		this.id = id;
		this.address = address;
		this.postalCode = postalCode;
		this.initialCapacity = initialCapacity;
	}

	public String id() {
		return id;
	}

	public String address() {
		return address;
	}

	public String postalCode() {
		return postalCode;
	}

	public Integer initialCapacity() {
		return initialCapacity;
	}

}

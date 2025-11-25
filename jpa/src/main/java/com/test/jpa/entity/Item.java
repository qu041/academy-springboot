package com.test.jpa.entity;

import com.test.jpa.model.ItemDTO;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Getter
@ToString
@Builder
@NoArgsConstructor //필수
@AllArgsConstructor
@Table(name = "tblItem") // JPA > DB > tblItem
public class Item {
	
	@Id //PK 필수!!
	@Column(name ="seq") //
	@SequenceGenerator(name="seqItemGen", allocationSize=1, sequenceName = "seqItem")
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "seqItemGen")
	private Long seq; //JPA 권장타입
	
	
	@Column(name ="name", nullable = false, length = 100 )
	private String name;
	
	@Column(name ="price" , nullable = false)
	private Integer price; //
	
	@Column(name ="color", nullable = false, length = 50 )
	private String color;
	
	@Column(name ="qty")
	private Integer qty;
	
	@Column(name ="description", length = 1000 )
	private String description;
	
	public ItemDTO toDTO() {
		
		return ItemDTO.builder()
					.seq(this.seq)
					.name(this.name)
					.price(this.price)
					.color(this.color)
					.qty(this.qty)
					.description(this.description)
					.build();
				
	}
	
	//Setter 역할
	public void update(String name, Integer price, String color, Integer qty, String description) {
		
		this.name = name;
		this.price = price;
		this.color = color;
		this.qty=qty;
		this.description=description;
		
	}

	
	
}

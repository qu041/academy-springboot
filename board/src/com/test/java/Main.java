package com.test.java;

import java.util.Scanner;

public class Main {

	
	public static void main(String[] args) {
		
		
		Scanner sc = new Scanner(System.in);
		
		while (true) {
			
			System.out.print("숫자를 입력하세요: ");
			
			if (!sc.hasNextInt()) {
				System.out.println("정수만 입력하세요!!!");
				sc.next();
				continue;
			}
			
			int num = sc.nextInt();
			
			if (num ==0) {
				
				System.out.println("프로그램을 종료합니다.");
				break;
				
			}
			System.out.printf("%d X %d = %d\n", num,num,num*num);
			
			
		}
		
		
		
	}
}

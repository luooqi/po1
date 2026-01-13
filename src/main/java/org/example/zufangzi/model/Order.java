package org.example.zufangzi.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.util.Date;

@Data
@Entity
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String orderNo; // 订单编号

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "buyer_id")
    private User buyer; // 下单人

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "house_id")
    private House house; // 房子

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seller_id")
    private User seller; // 房东

    private BigDecimal amount; // 金额

    private Integer leaseTerm; // 租期（月）

    private String status; // 状态：PENDING, PAID, COMPLETED, CANCELLED

    @CreationTimestamp
    private Date createTime; // 下单时间

    @UpdateTimestamp
    private Date updateTime;
}

package com.merida.tecnm.restaurant_backend.persistence;

import com.merida.tecnm.restaurant_backend.domain.Order;
import com.merida.tecnm.restaurant_backend.domain.OrderItem;
import com.merida.tecnm.restaurant_backend.domain.repository.OrderRepository;
import com.merida.tecnm.restaurant_backend.persistence.crud.PedidoCrudRepository;
import com.merida.tecnm.restaurant_backend.persistence.entity.Pedido;
import com.merida.tecnm.restaurant_backend.persistence.entity.PedidoPlatillo;
import com.merida.tecnm.restaurant_backend.persistence.mapper.OrderItemMapper;
import com.merida.tecnm.restaurant_backend.persistence.mapper.OrderMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Repository
public class PedidoRepository implements OrderRepository {

    @Autowired
    private PedidoCrudRepository pedidoCrudRepository;

    @Autowired
    private OrderMapper mapper;

    @Autowired
    private OrderItemMapper itemMapper;

    @Override
    public List<Order> getAll() {
        List<Pedido> pedidos = (List<Pedido>) pedidoCrudRepository.findAll();
        return mapper.toOrders(pedidos);
    }

    @Override
    public Optional<List<Order>> getByClient(String clientId) {
        return pedidoCrudRepository.findByIdCliente(clientId)
                .map(mapper::toOrders);
    }

    @Override
    public Optional<Order> getOrder(int orderId) {
        return pedidoCrudRepository.findById(orderId).map(mapper::toOrder);
    }

    @Override
    public Order save(Order order) {
        if (order.getOrderId() != null) {
            Optional<Pedido> existingOpt = pedidoCrudRepository.findById(order.getOrderId());
            if (existingOpt.isPresent()) {
                Pedido existing = existingOpt.get();
                existing.setIdCliente(order.getClientId());
                existing.setIdMesa(order.getTableId());
                existing.setFecha(order.getDate());
                existing.setMedioPago(order.getPaymentMethod());
                existing.setComentario(order.getComment());
                existing.setEstado(order.getState());
                syncItems(existing, order.getItems());
                return mapper.toOrder(pedidoCrudRepository.save(existing));
            }
        }

        Pedido pedido = mapper.toPedido(order);
        if (pedido.getPlatillos() != null) {
            pedido.getPlatillos().forEach(platillo -> platillo.setPedido(pedido));
        }
        return mapper.toOrder(pedidoCrudRepository.save(pedido));
    }

    private void syncItems(Pedido existing, List<OrderItem> items) {
        if (items == null) {
            return;
        }
        if (existing.getPlatillos() == null) {
            existing.setPlatillos(new ArrayList<>());
        }

        Map<Integer, PedidoPlatillo> currentByDish = existing.getPlatillos().stream()
                .filter(p -> p.getId() != null && p.getId().getIdPlatillo() != null)
                .collect(Collectors.toMap(p -> p.getId().getIdPlatillo(), Function.identity(), (a, b) -> a));

        List<Integer> incomingDishIds = items.stream()
                .map(OrderItem::getDishId)
                .toList();

        existing.getPlatillos().removeIf(p -> p.getId() == null || !incomingDishIds.contains(p.getId().getIdPlatillo()));

        for (OrderItem item : items) {
            if (item.getDishId() == null) {
                throw new IllegalArgumentException("Cada platillo del pedido debe especificar un dishId valido.");
            }
            PedidoPlatillo managed = currentByDish.get(item.getDishId());
            if (managed != null) {
                managed.setCantidad(item.getQuantity());
                managed.setTotal(item.getTotal());
                managed.setEstado(item.getActive());
            } else {
                PedidoPlatillo created = itemMapper.toPedidoPlatillo(item);
                if (created.getId() != null) {
                    created.getId().setIdPedido(existing.getIdPedido());
                }
                created.setPedido(existing);
                existing.getPlatillos().add(created);
            }
        }
    }

    @Override
    public void delete(int orderId) {
        pedidoCrudRepository.deleteById(orderId);
    }
}


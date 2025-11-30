package br.com.deborah.AtelieDebs.mapper;

import org.modelmapper.ModelMapper;
import java.util.ArrayList;
import java.util.List;

public class CustomModelMapper {

    private static final ModelMapper mapper = new ModelMapper();

    public static <O, D> D parseObject(O origin, Class<D> destination) {
        return mapper.map(origin, destination);
    }

    public static <O, D> List<D> parseObjectList(List<O> origin, Class<D> destination) {
        List<D> destinationList = new ArrayList<>();
        for (O o : origin) {
            destinationList.add(mapper.map(o, destination));
        }
        return destinationList;
    }
}

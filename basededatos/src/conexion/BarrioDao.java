package conexion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import tpfinal.Barrio;
import tpfinal.ComplejosHabitacionales;
import tpfinal.TrazadoFormal;
import tpfinal.UrbanizacionPlanificada;

public class BarrioDao {
	private Conexion c;
	private ComunaDao conexComuna;

	public BarrioDao(Conexion c, ComunaDao conexComuna) {
		this.c = c;
		this.conexComuna = conexComuna;
	}
	
	
	public void cargarBarrio(Barrio b, String numeroSedeComuna) {
		String sql = "INSERT INTO `tpfinalnk`.`barrio`(`Nombre`,`Superficie`,`CantEdificios`,`PorcentajeAsfalto`,`NumLey`,`ConexionAgua`,`CantMonoblock`,`TieneConsorcio`,`Comuna_idComuna`) VALUES(?,?,?,?,?,?,?,?,?);";
		
		try(Connection conexion = c.conectar()) {
			int idComuna = conexComuna.conseguirId(numeroSedeComuna,conexion);
			PreparedStatement stmt = conexion.prepareStatement(sql);
			
			stmt.setString(1, b.getNombre());
			stmt.setFloat(2, b.getSuperficieHectarea());
			
			stmt.setInt(9, idComuna);
			
			for(int i = 3;i<9;i++) {
				stmt.setObject(i, null);
			}
			
			
			if(b instanceof ComplejosHabitacionales) {
				ComplejosHabitacionales barrioCH = (ComplejosHabitacionales) b; 
				
				stmt.setInt(7, barrioCH.getCantMonoblocks());
				stmt.setBoolean(8,barrioCH.getSiTieneConsorcio());
				
			}
			else if(b instanceof TrazadoFormal) {
				
				TrazadoFormal barrioTF = (TrazadoFormal) b;
				
				stmt.setInt(3, barrioTF.getCantEdificios());
				stmt.setInt(4, barrioTF.getPorcetajeAsfalto());
			}
			else if(b instanceof UrbanizacionPlanificada) {
				UrbanizacionPlanificada barrioUP = (UrbanizacionPlanificada) b;
				
				stmt.setString(5, barrioUP.getLeyLegislatura());
				stmt.setBoolean(6, barrioUP.getConexionAguaPotable());
				
			}
			
			stmt.executeUpdate();
			
		}catch(SQLException e){
			e.printStackTrace();
			
		}		
				
	}
	
	public boolean eliminarBarrioSeleccionado(String nombreBarrio) {
		
		String sql = "DELETE FROM barrio WHERE nombre = ?";
		int filasAfectadas = 0;
		try(Connection conexion = c.conectar()) {
		
			PreparedStatement stmt = conexion.prepareStatement(sql);
	
	        stmt.setString(1, nombreBarrio);
	        
	        filasAfectadas = stmt.executeUpdate();
	
		
		}catch(SQLException e){
			e.printStackTrace();
			
		}
		
		return filasAfectadas > 0;
	}
	
	public void modificarBarrioElegido(Barrio b, String nombreBarrioAntiguo, String numeroSedeComuna) {

    String nombre = b.getNombre();
    float superficie = b.getSuperficieHectarea();

    String sql = "UPDATE `Barrio` "
            + "SET "
            + "`Nombre` = ?, `Superficie` = ?, "
            + "`CantEdificios` = ?, `PorcentajeAsfalto` = ?, "
            + "`NumLey` = ?, `ConexionAgua` = ?, "
            + "`CantMonoblock` = ?, `TieneConsorcio` = ?, "
            + "`Comuna_idComuna` = ? "
            + "WHERE `Nombre` = ?;";

    try (Connection conexion = c.conectar();
         PreparedStatement stmt = conexion.prepareStatement(sql)) {

        stmt.setString(1, nombre);
        stmt.setFloat(2, superficie);
        stmt.setInt(9, conexComuna.conseguirId(numeroSedeComuna, conexion));
        stmt.setString(10, nombreBarrioAntiguo);

        for (int i = 3; i < 9; i++) {
            stmt.setObject(i, null);
        }

        if (b instanceof ComplejosHabitacionales) {

            ComplejosHabitacionales barrioCH = (ComplejosHabitacionales) b;

            stmt.setInt(7, barrioCH.getCantMonoblocks());
            stmt.setBoolean(8, barrioCH.getSiTieneConsorcio());

        } else if (b instanceof TrazadoFormal) {

            TrazadoFormal barrioTF = (TrazadoFormal) b;

            stmt.setInt(3, barrioTF.getCantEdificios());
            stmt.setInt(4, barrioTF.getPorcetajeAsfalto());

        } else if (b instanceof UrbanizacionPlanificada) {

            UrbanizacionPlanificada barrioUP = (UrbanizacionPlanificada) b;

            stmt.setString(5, barrioUP.getLeyLegislatura());
            stmt.setBoolean(6, barrioUP.getConexionAguaPotable());
        }

        stmt.executeUpdate();

    } catch (SQLException e) {
        e.printStackTrace();
    }
}

	public Barrio buscarBarrioPorNombre(String nombreBarrioAntiguo){
		Barrio b = null;
		
		
		String nombre;
	    float superficie;
	    
	    int cantMonoblock;
	    boolean tieneConsorcio;
	    
	    int cantEdificios;
	    int porcentajeAsf;
	    
	    String numLey;
	    boolean conexionAgua;
	    
	    boolean esComplejo;
	    boolean esTrazadoFormal;
	    String sql = "SELECT * FROM barrio WHERE nombre = ?";

	    try(Connection conexion = c.conectar()) {
	        PreparedStatement stmt = conexion.prepareStatement(sql);
	        
	        stmt.setString(1, nombreBarrioAntiguo);
	        
	        ResultSet rs = stmt.executeQuery();
	        
	        
	        while(rs.next()) {
	       	 	
	 		   nombre = rs.getString("nombre");
	 		   superficie = rs.getFloat("Superficie");
	 		   	
	 		   cantMonoblock = rs.getInt("CantMonoblock");
	 		   tieneConsorcio = rs.getBoolean("TieneConsorcio");
	 		   
	 		   esComplejo = !rs.wasNull();
	 		        
	 		        
	 		   porcentajeAsf = rs.getInt("PorcentajeAsfalto");
	 		   cantEdificios = rs.getInt("CantEdificios");
	 		        	
	 		   esTrazadoFormal = !rs.wasNull();
	 		        	
	 		   numLey = rs.getString("Numley"); 
	 		   conexionAgua = rs.getBoolean("ConexionAgua");
	 		        	
	 		        	
	 		   if(esComplejo) 
	 		   {
	 			   b = (Barrio) new ComplejosHabitacionales(nombre,superficie, cantMonoblock,tieneConsorcio);
	 		   }
	 		   else if(esTrazadoFormal) {
	 			   b = (Barrio) new TrazadoFormal(nombre,superficie,cantEdificios, porcentajeAsf);
	 		   }
	 		   else {
	 			   b = (Barrio) new UrbanizacionPlanificada(nombre,superficie,numLey,conexionAgua);
	 		   }

	            
	        }

	    } catch (SQLException e) {
	        e.printStackTrace();
	        
	    }		
	    
		return b;
	}
	
	public ArrayList<Barrio> conseguirTodosLosBarrios(){
		ArrayList<Barrio> barrios = new ArrayList<>();
		Barrio b;
			
		String nombre;
		float superficie;
		    
		int cantMonoblock;
		boolean tieneConsorcio;
		   
		int porcentajeAsf;
		int cantEdificios;

		String numLey;
		boolean conexionAgua;
		
		boolean esComplejo;
		boolean esTrazadoFormal;
		
		String sql = "SELECT * FROM barrio";
		
		try(Connection conexion = c.conectar()) {
		 PreparedStatement stmt = conexion.prepareStatement(sql);
		 ResultSet rs = stmt.executeQuery();
			
		 while (rs.next()) 
		 {
			 
			   	 	
			 nombre = rs.getString("nombre");
	 		 superficie = rs.getFloat("Superficie");
	 		   	
	 		 cantMonoblock = rs.getInt("CantMonoblock");
	 		 tieneConsorcio = rs.getBoolean("TieneConsorcio");
	 		   
	 		 esComplejo = !rs.wasNull();
	 		        
	 		        
	 		 porcentajeAsf = rs.getInt("PorcentajeAsfalto");
	 		 cantEdificios = rs.getInt("CantEdificios");
	 		        	
	 		 esTrazadoFormal = !rs.wasNull();
	 		        	
	 		 numLey = rs.getString("Numley"); 
	 		 conexionAgua = rs.getBoolean("ConexionAgua");
		        	
		   if(esComplejo) 
		   {
			   b = (Barrio) new ComplejosHabitacionales(nombre,superficie, cantMonoblock,tieneConsorcio);
		   }
		   else if(esTrazadoFormal) {
			   b = (Barrio) new TrazadoFormal(nombre,superficie,cantEdificios, porcentajeAsf);
		   }
		   else {
			   b = (Barrio) new UrbanizacionPlanificada(nombre,superficie,numLey,conexionAgua);
		   }
		        	
		   barrios.add(b);
		  }

		} catch (SQLException e) {
			e.printStackTrace();
		}

		return barrios;
	}
	
	public boolean existeBarrioConEsteNombre(String nombreBarrioACheckear) {

		boolean existe = false;
		
		String sql = "SELECT * FROM barrio WHERE nombre = ?";
		
		try(Connection conexion = c.conectar()){
			PreparedStatement stmt = conexion.prepareStatement(sql);
			
			stmt.setString(1, nombreBarrioACheckear);
			
			ResultSet rs = stmt.executeQuery();
			
			if(rs.next()) {
				existe = true;
			}
			
			
		}catch(SQLException e) {
			
			e.printStackTrace();
		}
		
		return existe;
	}
	
	public String conseguirNumeroSedeBarrioAsociado(String nombreBarrio) {
		String numeroSede = null;
		
		String sql = "SELECT c.NumeroSede " 
				+"FROM Barrio b "
				+"INNER JOIN Comuna c "
				+"ON b.Comuna_IdComuna = c.IdComuna "
				+"WHERE b.nombre = ?";
		
		try(Connection conexion = c.conectar()){
			PreparedStatement stmt = conexion.prepareStatement(sql);
			stmt.setString(1, nombreBarrio);
			
			ResultSet rs = stmt.executeQuery();
			
			while(rs.next()) {
				numeroSede = rs.getString("NumeroSede");
			}
			
		}
		catch(SQLException e) {
			e.printStackTrace();
		}
		
		return numeroSede;
	}
	
}